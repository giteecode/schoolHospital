/**
 * 身份证号工具函数
 */

/**
 * 从身份证号获取性别
 * @param {string} idCard - 身份证号
 * @returns {string} 性别：男/女/未知
 */
export function getGenderFromIdCard(idCard) {
  if (!idCard || typeof idCard !== 'string') {
    return '未知'
  }

  // 15位或18位身份证号
  if (idCard.length === 15) {
    // 第15位是性别位
    const genderCode = parseInt(idCard.charAt(14))
    return genderCode % 2 === 0 ? '女' : '男'
  } else if (idCard.length === 18) {
    // 第17位是性别位
    const genderCode = parseInt(idCard.charAt(16))
    return genderCode % 2 === 0 ? '女' : '男'
  }

  return '未知'
}

/**
 * 从身份证号获取年龄
 * @param {string} idCard - 身份证号
 * @returns {number|string} 年龄或'未知'
 */
export function getAgeFromIdCard(idCard) {
  if (!idCard || typeof idCard !== 'string') {
    return '未知'
  }

  let birthYear, birthMonth, birthDay

  if (idCard.length === 15) {
    // 15位身份证号：第7-12位是出生日期(YYMMDD)
    birthYear = parseInt('19' + idCard.substring(6, 8))
    birthMonth = parseInt(idCard.substring(8, 10))
    birthDay = parseInt(idCard.substring(10, 12))
  } else if (idCard.length === 18) {
    // 18位身份证号：第7-14位是出生日期(YYYYMMDD)
    birthYear = parseInt(idCard.substring(6, 10))
    birthMonth = parseInt(idCard.substring(10, 12))
    birthDay = parseInt(idCard.substring(12, 14))
  } else {
    return '未知'
  }

  // 验证日期有效性
  if (!birthYear || !birthMonth || !birthDay) {
    return '未知'
  }

  // 计算年龄
  const today = new Date()
  const currentYear = today.getFullYear()
  const currentMonth = today.getMonth() + 1
  const currentDay = today.getDate()

  let age = currentYear - birthYear

  // 如果今年的生日还没到，年龄减1
  if (currentMonth < birthMonth || (currentMonth === birthMonth && currentDay < birthDay)) {
    age--
  }

  return age >= 0 ? age : '未知'
}

/**
 * 从身份证号获取出生日期
 * @param {string} idCard - 身份证号
 * @returns {string} 出生日期 YYYY-MM-DD 或 '未知'
 */
export function getBirthDateFromIdCard(idCard) {
  if (!idCard || typeof idCard !== 'string') {
    return '未知'
  }

  let birthYear, birthMonth, birthDay

  if (idCard.length === 15) {
    birthYear = '19' + idCard.substring(6, 8)
    birthMonth = idCard.substring(8, 10)
    birthDay = idCard.substring(10, 12)
  } else if (idCard.length === 18) {
    birthYear = idCard.substring(6, 10)
    birthMonth = idCard.substring(10, 12)
    birthDay = idCard.substring(12, 14)
  } else {
    return '未知'
  }

  return `${birthYear}-${birthMonth}-${birthDay}`
}

/**
 * 验证身份证号格式是否正确
 * @param {string} idCard - 身份证号
 * @returns {boolean} 是否有效
 */
export function validateIdCard(idCard) {
  if (!idCard || typeof idCard !== 'string') {
    return false
  }

  // 15位或18位
  if (idCard.length !== 15 && idCard.length !== 18) {
    return false
  }

  // 18位身份证号校验
  if (idCard.length === 18) {
    // 前17位必须是数字
    const first17 = idCard.substring(0, 17)
    if (!/^\d{17}$/.test(first17)) {
      return false
    }

    // 最后一位可以是数字或X
    const last = idCard.charAt(17)
    if (!/^[\dXx]$/.test(last)) {
      return false
    }

    // 校验码验证
    const weights = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2]
    const checkCodes = ['1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2']

    let sum = 0
    for (let i = 0; i < 17; i++) {
      sum += parseInt(first17.charAt(i)) * weights[i]
    }

    const checkCode = checkCodes[sum % 11]
    return last.toUpperCase() === checkCode
  }

  // 15位身份证号只验证是否全是数字
  return /^\d{15}$/.test(idCard)
}

/**
 * 格式化身份证号（隐藏中间部分）
 * @param {string} idCard - 身份证号
 * @returns {string} 格式化后的身份证号
 */
export function formatIdCard(idCard) {
  if (!idCard || typeof idCard !== 'string') {
    return ''
  }

  if (idCard.length === 18) {
    return idCard.substring(0, 6) + '********' + idCard.substring(14)
  } else if (idCard.length === 15) {
    return idCard.substring(0, 6) + '*****' + idCard.substring(11)
  }

  return idCard
}
