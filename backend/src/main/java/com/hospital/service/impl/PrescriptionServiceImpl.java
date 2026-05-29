package com.hospital.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hospital.dto.PrescriptionDTO;
import com.hospital.dto.PrescriptionDetailDTO;
import com.hospital.entity.*;
import com.hospital.exception.BusinessException;
import com.hospital.mapper.*;
import com.hospital.service.PrescriptionService;
import com.hospital.utils.UserContext;
import com.hospital.vo.MedicineVO;
import com.hospital.vo.PrescriptionDetailVO;
import com.hospital.vo.PrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 处方服务实现类
 */
@Slf4j
@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    @Autowired
    private PrescriptionDetailMapper prescriptionDetailMapper;

    @Autowired
    private MedicineMapper medicineMapper;

    @Autowired
    private MedicineInventoryMapper inventoryMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DoctorInfoMapper doctorInfoMapper;

    @Autowired
    private DepartmentMapper departmentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrescriptionVO createPrescription(PrescriptionDTO dto) {
        if (dto.getDoctorId() == null) {
            throw new BusinessException("医生ID不能为空");
        }

        // 验证医生信息
        DoctorInfo doctorInfo = doctorInfoMapper.selectById(dto.getDoctorId());
        if (doctorInfo == null) {
            throw new BusinessException("医生信息不存在");
        }

        // 验证药品库存
        checkMedicineStock(dto.getMedicines());

        // 创建处方
        Prescription prescription = new Prescription();
        prescription.setPrescriptionNo(generatePrescriptionNo());
        prescription.setMedicalRecordId(dto.getMedicalRecordId());
        prescription.setPatientId(dto.getPatientId());
        prescription.setDoctorId(doctorInfo.getId());
        prescription.setPrescriptionType(dto.getPrescriptionType());
        prescription.setRemark(dto.getRemark());
        prescription.setStatus(1); // 默认待缴费

        // 计算总金额
        BigDecimal totalAmount = dto.getMedicines().stream()
            .map(PrescriptionDetailDTO::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        prescription.setTotalAmount(totalAmount);

        prescriptionMapper.insert(prescription);

        // 创建处方明细
        for (PrescriptionDetailDTO detailDTO : dto.getMedicines()) {
            PrescriptionDetail detail = new PrescriptionDetail();
            BeanUtils.copyProperties(detailDTO, detail);
            detail.setPrescriptionId(prescription.getId());
            prescriptionDetailMapper.insert(detail);
        }

        log.info("创建处方成功，处方ID: {}, 处方编号: {}", prescription.getId(), prescription.getPrescriptionNo());

        return getPrescriptionDetail(prescription.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PrescriptionVO updatePrescription(PrescriptionDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("处方ID不能为空");
        }

        if (dto.getDoctorId() == null) {
            throw new BusinessException("医生ID不能为空");
        }

        // 查询处方
        Prescription prescription = prescriptionMapper.selectById(dto.getId());
        if (prescription == null) {
            throw new BusinessException("处方不存在");
        }

        // 验证医生信息
        DoctorInfo doctorInfo = doctorInfoMapper.selectById(dto.getDoctorId());
        if (doctorInfo == null) {
            throw new BusinessException("医生信息不存在");
        }

        // 权限检查
        if (!prescription.getDoctorId().equals(doctorInfo.getId())) {
            throw new BusinessException("无权编辑此处方");
        }

        // 状态检查：只能编辑未缴费的处方
        if (prescription.getStatus() != 1) {
            throw new BusinessException("只能编辑未缴费的处方");
        }

        // 验证药品库存
        checkMedicineStock(dto.getMedicines());

        // 更新处方
        prescription.setPrescriptionType(dto.getPrescriptionType());
        prescription.setRemark(dto.getRemark());

        // 重新计算总金额
        BigDecimal totalAmount = dto.getMedicines().stream()
            .map(PrescriptionDetailDTO::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        prescription.setTotalAmount(totalAmount);

        prescriptionMapper.updateById(prescription);

        // 查询现有明细
        LambdaQueryWrapper<PrescriptionDetail> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PrescriptionDetail::getPrescriptionId, prescription.getId());
        List<PrescriptionDetail> existingDetails = prescriptionDetailMapper.selectList(queryWrapper);

        // 构建现有明细ID集合
        List<Long> existingDetailIds = existingDetails.stream()
            .map(PrescriptionDetail::getId)
            .collect(Collectors.toList());

        // 构建新提交的明细ID集合
        List<Long> submittedDetailIds = dto.getMedicines().stream()
            .map(PrescriptionDetailDTO::getId)
            .filter(id -> id != null)
            .collect(Collectors.toList());

        // 删除不在新提交列表中的明细（用户删除的药品）
        List<Long> toDeleteIds = existingDetailIds.stream()
            .filter(id -> !submittedDetailIds.contains(id))
            .collect(Collectors.toList());
        if (!toDeleteIds.isEmpty()) {
            prescriptionDetailMapper.deleteBatchIds(toDeleteIds);
            log.info("删除处方明细，IDs: {}", toDeleteIds);
        }

        // 处理新提交的明细
        for (PrescriptionDetailDTO detailDTO : dto.getMedicines()) {
            if (detailDTO.getId() != null) {
                // 更新现有明细
                PrescriptionDetail detail = prescriptionDetailMapper.selectById(detailDTO.getId());
                if (detail != null && detail.getPrescriptionId().equals(prescription.getId())) {
                    BeanUtils.copyProperties(detailDTO, detail, "id", "prescriptionId");
                    prescriptionDetailMapper.updateById(detail);
                    log.info("更新处方明细，ID: {}", detail.getId());
                }
            } else {
                // 新增明细
                PrescriptionDetail detail = new PrescriptionDetail();
                BeanUtils.copyProperties(detailDTO, detail);
                detail.setPrescriptionId(prescription.getId());
                prescriptionDetailMapper.insert(detail);
                log.info("新增处方明细，药品: {}", detail.getMedicineName());
            }
        }

        log.info("更新处方成功，处方ID: {}", prescription.getId());

        return getPrescriptionDetail(prescription.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePrescription(Long id) {
        Long doctorId = UserContext.getUserId();
        if (doctorId == null) {
            throw new BusinessException("请先登录");
        }

        Prescription prescription = prescriptionMapper.selectById(id);
        if (prescription == null) {
            throw new BusinessException("处方不存在");
        }

        // 验证医生信息
        DoctorInfo doctorInfo = doctorInfoMapper.selectById(prescription.getDoctorId());
        if (doctorInfo == null) {
            throw new BusinessException("医生信息不存在");
        }

        // 权限检查：只有创建该处方的医生才能删除
        if (!doctorInfo.getUserId().equals(doctorId)) {
            throw new BusinessException("无权删除此处方");
        }

        // 状态检查：只能删除未缴费的处方
        if (prescription.getStatus() != 1) {
            throw new BusinessException("只能删除未缴费的处方");
        }

        // 删除处方明细
        LambdaQueryWrapper<PrescriptionDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(PrescriptionDetail::getPrescriptionId, id);
        prescriptionDetailMapper.delete(detailWrapper);

        // 删除处方
        prescriptionMapper.deleteById(id);
        log.info("删除处方成功，处方ID: {}", id);
    }

    @Override
    public PrescriptionVO getPrescriptionDetail(Long id) {
        Prescription prescription = prescriptionMapper.selectById(id);
        if (prescription == null) {
            throw new BusinessException("处方不存在");
        }

        return convertToVO(prescription);
    }

    @Override
    public Page<PrescriptionVO> getMyPrescriptions(Integer pageNum, Integer pageSize, String patientName, Integer prescriptionType, LocalDate startDate, LocalDate endDate) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("请先登录");
        }

        // 获取医生信息
        DoctorInfo doctorInfo = doctorInfoMapper.selectOne(
            new LambdaQueryWrapper<DoctorInfo>().eq(DoctorInfo::getUserId, userId)
        );
        if (doctorInfo == null) {
            throw new BusinessException("医生信息不存在");
        }

        Page<Prescription> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Prescription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Prescription::getDoctorId, doctorInfo.getId());

        // 患者姓名搜索
        if (StringUtils.hasText(patientName)) {
            LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.like(SysUser::getRealName, patientName)
                      .eq(SysUser::getUserType, 1);
            List<SysUser> patients = userMapper.selectList(userWrapper);
            if (!patients.isEmpty()) {
                List<Long> patientIds = patients.stream().map(SysUser::getId).collect(Collectors.toList());
                wrapper.in(Prescription::getPatientId, patientIds);
            } else {
                return new Page<>(pageNum, pageSize, 0);
            }
        }

        // 处方类型筛选
        if (prescriptionType != null) {
            wrapper.eq(Prescription::getPrescriptionType, prescriptionType);
        }

        // 日期范围搜索
        if (startDate != null) {
            wrapper.ge(Prescription::getCreateTime, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.le(Prescription::getCreateTime, endDate.atTime(23, 59, 59));
        }

        wrapper.orderByDesc(Prescription::getCreateTime);

        Page<Prescription> prescriptionPage = prescriptionMapper.selectPage(page, wrapper);
        Page<PrescriptionVO> voPage = new Page<>(prescriptionPage.getCurrent(), prescriptionPage.getSize(), prescriptionPage.getTotal());
        voPage.setRecords(prescriptionPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList()));

        return voPage;
    }

    @Override
    public List<MedicineVO> getAvailableMedicines(String keyword) {
        LambdaQueryWrapper<Medicine> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Medicine::getStatus, 1); // 只查询启用的药品

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Medicine::getMedicineName, keyword)
                             .or()
                             .like(Medicine::getMedicineCode, keyword));
        }

        List<Medicine> medicines = medicineMapper.selectList(wrapper);
        List<MedicineVO> voList = new ArrayList<>();

        for (Medicine medicine : medicines) {
            MedicineVO vo = new MedicineVO();
            BeanUtils.copyProperties(medicine, vo);

            // 查询库存
            LambdaQueryWrapper<MedicineInventory> invWrapper = new LambdaQueryWrapper<>();
            invWrapper.eq(MedicineInventory::getMedicineId, medicine.getId());
            MedicineInventory inventory = inventoryMapper.selectOne(invWrapper);
            if (inventory != null) {
                vo.setStock(inventory.getQuantity());
            } else {
                vo.setStock(0);
            }

            voList.add(vo);
        }

        return voList;
    }

    @Override
    public Page<PrescriptionVO> doctorListPrescriptions(Integer pageNum, Integer pageSize, String patientName, Integer prescriptionType, Integer status) {
        return getMyPrescriptions(pageNum, pageSize, patientName, prescriptionType, null, null);
    }

    @Override
    public Page<PrescriptionVO> adminListPrescriptions(Integer pageNum, Integer pageSize, Long departmentId, Long doctorId, String patientName, Integer prescriptionType, Integer status, LocalDate startDate, LocalDate endDate) {
        Page<Prescription> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Prescription> wrapper = new LambdaQueryWrapper<>();

        // 科室筛选
        if (departmentId != null) {
            LambdaQueryWrapper<DoctorInfo> doctorWrapper = new LambdaQueryWrapper<>();
            doctorWrapper.eq(DoctorInfo::getDepartmentId, departmentId);
            List<DoctorInfo> doctors = doctorInfoMapper.selectList(doctorWrapper);
            if (!doctors.isEmpty()) {
                List<Long> doctorIds = doctors.stream().map(DoctorInfo::getId).collect(Collectors.toList());
                wrapper.in(Prescription::getDoctorId, doctorIds);
            } else {
                return new Page<>(pageNum, pageSize, 0);
            }
        }

        // 医生筛选
        if (doctorId != null) {
            wrapper.eq(Prescription::getDoctorId, doctorId);
        }

        // 患者姓名搜索
        if (StringUtils.hasText(patientName)) {
            LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.like(SysUser::getRealName, patientName)
                      .eq(SysUser::getUserType, 1);
            List<SysUser> patients = userMapper.selectList(userWrapper);
            if (!patients.isEmpty()) {
                List<Long> patientIds = patients.stream().map(SysUser::getId).collect(Collectors.toList());
                wrapper.in(Prescription::getPatientId, patientIds);
            } else {
                return new Page<>(pageNum, pageSize, 0);
            }
        }

        // 处方类型筛选
        if (prescriptionType != null) {
            wrapper.eq(Prescription::getPrescriptionType, prescriptionType);
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(Prescription::getStatus, status);
        }

        // 日期范围搜索
        if (startDate != null) {
            wrapper.ge(Prescription::getCreateTime, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.le(Prescription::getCreateTime, endDate.atTime(23, 59, 59));
        }

        wrapper.orderByDesc(Prescription::getCreateTime);

        Page<Prescription> prescriptionPage = prescriptionMapper.selectPage(page, wrapper);
        Page<PrescriptionVO> voPage = new Page<>(prescriptionPage.getCurrent(), prescriptionPage.getSize(), prescriptionPage.getTotal());
        voPage.setRecords(prescriptionPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList()));

        return voPage;
    }

    @Override
    public List<PrescriptionVO> getPatientPrescriptions(Long patientId) {
        LambdaQueryWrapper<Prescription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Prescription::getPatientId, patientId)
               .orderByDesc(Prescription::getCreateTime);

        List<Prescription> prescriptions = prescriptionMapper.selectList(wrapper);
        return prescriptions.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<PrescriptionVO> getMedicalRecordPrescriptions(Long medicalRecordId) {
        LambdaQueryWrapper<Prescription> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Prescription::getMedicalRecordId, medicalRecordId)
               .orderByDesc(Prescription::getCreateTime);

        List<Prescription> prescriptions = prescriptionMapper.selectList(wrapper);
        return prescriptions.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public java.util.Map<String, Object> getPrescriptionStatistics() {
        java.util.Map<String, Object> statistics = new java.util.HashMap<>();

        // 总处方数
        Long totalPrescriptions = prescriptionMapper.selectCount(null);
        statistics.put("totalPrescriptions", totalPrescriptions);

        // 总金额
        LambdaQueryWrapper<Prescription> amountWrapper = new LambdaQueryWrapper<>();
        List<Prescription> allPrescriptions = prescriptionMapper.selectList(amountWrapper);
        BigDecimal totalAmount = allPrescriptions.stream()
            .map(Prescription::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        statistics.put("totalAmount", totalAmount);

        // 今日新增
        LambdaQueryWrapper<Prescription> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(Prescription::getCreateTime, LocalDate.now().atStartOfDay());
        Long todayPrescriptions = prescriptionMapper.selectCount(todayWrapper);
        statistics.put("todayPrescriptions", todayPrescriptions);

        // 未缴费数量
        LambdaQueryWrapper<Prescription> unpaidWrapper = new LambdaQueryWrapper<>();
        unpaidWrapper.eq(Prescription::getStatus, 1);
        Long unpaidPrescriptions = prescriptionMapper.selectCount(unpaidWrapper);
        statistics.put("unpaidPrescriptions", unpaidPrescriptions);

        return statistics;
    }

    @Override
    public void exportPrescriptions(javax.servlet.http.HttpServletResponse response, Long departmentId, Long doctorId, String patientName, Integer prescriptionType, Integer status, LocalDate startDate, LocalDate endDate) {
        // 查询所有符合条件的处方
        LambdaQueryWrapper<Prescription> wrapper = new LambdaQueryWrapper<>();

        // 科室筛选
        if (departmentId != null) {
            LambdaQueryWrapper<DoctorInfo> doctorWrapper = new LambdaQueryWrapper<>();
            doctorWrapper.eq(DoctorInfo::getDepartmentId, departmentId);
            List<DoctorInfo> doctors = doctorInfoMapper.selectList(doctorWrapper);
            if (!doctors.isEmpty()) {
                List<Long> doctorIds = doctors.stream().map(DoctorInfo::getId).collect(Collectors.toList());
                wrapper.in(Prescription::getDoctorId, doctorIds);
            } else {
                return;
            }
        }

        // 医生筛选
        if (doctorId != null) {
            wrapper.eq(Prescription::getDoctorId, doctorId);
        }

        // 患者姓名搜索
        if (StringUtils.hasText(patientName)) {
            LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.like(SysUser::getRealName, patientName).eq(SysUser::getUserType, 1);
            List<SysUser> patients = userMapper.selectList(userWrapper);
            if (!patients.isEmpty()) {
                List<Long> patientIds = patients.stream().map(SysUser::getId).collect(Collectors.toList());
                wrapper.in(Prescription::getPatientId, patientIds);
            } else {
                return;
            }
        }

        // 处方类型筛选
        if (prescriptionType != null) {
            wrapper.eq(Prescription::getPrescriptionType, prescriptionType);
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(Prescription::getStatus, status);
        }

        // 日期范围搜索
        if (startDate != null) {
            wrapper.ge(Prescription::getCreateTime, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.le(Prescription::getCreateTime, endDate.atTime(23, 59, 59));
        }

        wrapper.orderByDesc(Prescription::getCreateTime);

        List<Prescription> prescriptions = prescriptionMapper.selectList(wrapper);
        List<PrescriptionVO> voList = prescriptions.stream().map(this::convertToVO).collect(Collectors.toList());

        // 构建导出数据
        List<java.util.Map<String, Object>> rows = new ArrayList<>();
        for (PrescriptionVO vo : voList) {
            java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
            row.put("处方编号", vo.getPrescriptionNo());
            row.put("患者姓名", vo.getPatientName());
            row.put("医生姓名", vo.getDoctorName());
            row.put("科室", vo.getDepartmentName());
            row.put("处方类型", vo.getPrescriptionTypeName());
            row.put("总金额", vo.getTotalAmount());
            row.put("状态", vo.getStatusName());
            row.put("备注", vo.getRemark() != null ? vo.getRemark() : "");
            row.put("开具时间", vo.getCreateTime() != null ? vo.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
            rows.add(row);
        }

        // 使用 Hutool 导出 Excel
        cn.hutool.poi.excel.ExcelWriter writer = cn.hutool.poi.excel.ExcelUtil.getWriter(true);
        writer.write(rows, true);

        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = java.net.URLEncoder.encode("处方列表_" + java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")), "UTF-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

            javax.servlet.ServletOutputStream out = response.getOutputStream();
            writer.flush(out, true);
            writer.close();
            out.close();
        } catch (java.io.IOException e) {
            log.error("导出处方列表失败", e);
            throw new BusinessException("导出失败");
        }
    }

    /**
     * 生成处方编号
     * 格式：RX + 年月日 + 3位流水号
     */
    private String generatePrescriptionNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Integer maxSeq = prescriptionMapper.getMaxSeqByDate(dateStr);
        int seq = (maxSeq == null ? 0 : maxSeq) + 1;
        return "RX" + dateStr + String.format("%03d", seq);
    }

    /**
     * 检查药品库存
     */
    private void checkMedicineStock(List<PrescriptionDetailDTO> medicines) {
        for (PrescriptionDetailDTO detail : medicines) {
            Medicine medicine = medicineMapper.selectById(detail.getMedicineId());
            if (medicine == null) {
                throw new BusinessException("药品不存在：" + detail.getMedicineName());
            }

            if (medicine.getStatus() != 1) {
                throw new BusinessException("药品已停用：" + medicine.getMedicineName());
            }

            // 查询库存
            LambdaQueryWrapper<MedicineInventory> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MedicineInventory::getMedicineId, detail.getMedicineId());
            MedicineInventory inventory = inventoryMapper.selectOne(wrapper);

            if (inventory == null || inventory.getQuantity() < detail.getQuantity()) {
                throw new BusinessException("药品【" + medicine.getMedicineName() + "】库存不足");
            }
        }
    }

    /**
     * 转换为VO
     */
    private PrescriptionVO convertToVO(Prescription prescription) {
        PrescriptionVO vo = new PrescriptionVO();
        BeanUtils.copyProperties(prescription, vo);

        // 查询患者信息
        SysUser patient = userMapper.selectById(prescription.getPatientId());
        if (patient != null) {
            vo.setPatientName(patient.getRealName());
        }

        // 查询医生信息
        DoctorInfo doctorInfo = doctorInfoMapper.selectById(prescription.getDoctorId());
        if (doctorInfo != null) {
            SysUser doctor = userMapper.selectById(doctorInfo.getUserId());
            if (doctor != null) {
                vo.setDoctorName(doctor.getRealName());
            }

            // 查询科室信息
            Department department = departmentMapper.selectById(doctorInfo.getDepartmentId());
            if (department != null) {
                vo.setDepartmentName(department.getDeptName());
            }
        }

        // 设置处方类型名称
        vo.setPrescriptionTypeName(prescription.getPrescriptionType() == 1 ? "西药" : "中药");

        // 设置状态名称
        String statusName = "";
        switch (prescription.getStatus()) {
            case 1: statusName = "待缴费"; break;
            case 2: statusName = "已缴费"; break;
            case 3: statusName = "已取药"; break;
        }
        vo.setStatusName(statusName);

        // 查询处方明细
        LambdaQueryWrapper<PrescriptionDetail> detailWrapper = new LambdaQueryWrapper<>();
        detailWrapper.eq(PrescriptionDetail::getPrescriptionId, prescription.getId());
        List<PrescriptionDetail> details = prescriptionDetailMapper.selectList(detailWrapper);

        List<PrescriptionDetailVO> detailVOs = details.stream().map(detail -> {
            PrescriptionDetailVO detailVO = new PrescriptionDetailVO();
            BeanUtils.copyProperties(detail, detailVO);

            // 查询药品规格
            Medicine medicine = medicineMapper.selectById(detail.getMedicineId());
            if (medicine != null) {
                detailVO.setSpecification(medicine.getSpecification());
            }

            return detailVO;
        }).collect(Collectors.toList());

        vo.setDetails(detailVOs);

        return vo;
    }
}
