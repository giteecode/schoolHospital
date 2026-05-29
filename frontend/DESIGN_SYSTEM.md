# 校医院管理系统 UI 设计系统文档

## 📋 概述

本文档描述了校医院管理系统的完整 UI 设计系统，包括配色方案、字体系统、组件规范和设计原则。

## 🎨 设计理念

### 核心价值
- **专业可信** - 使用医疗行业标准的配色和视觉语言
- **清晰易读** - 高对比度、清晰的层级结构
- **温暖友好** - 柔和的圆角、舒适的间距
- **高效操作** - 减少点击步骤、快速访问核心功能

### 设计原则
1. **一致性** - 保持视觉和交互的一致性
2. **可访问性** - 符合 WCAG 2.1 AA 标准
3. **响应式** - 适配各种屏幕尺寸
4. **性能优先** - 优化加载速度和动画性能

## 🎨 配色方案

### 主色调 - 医疗蓝
代表信任、专业和科技感

```css
--primary-500: #2196F3  /* 主色 */
--primary-600: #1E88E5  /* 悬停状态 */
--primary-700: #1976D2  /* 按下状态 */
```

### 辅助色

#### 成功色 - 医疗绿
```css
--success-500: #4CAF50  /* 健康、生命 */
```

#### 警告色
```css
--warning-500: #FF9800  /* 提醒、注意 */
```

#### 错误色
```css
--error-500: #F44336  /* 紧急、危险 */
```

#### 信息色
```css
--info-500: #03A9F4  /* 提示、说明 */
```

### 中性色
```css
--gray-50: #FAFAFA   /* 背景 */
--gray-100: #F5F5F5  /* 次级背景 */
--gray-500: #9E9E9E  /* 禁用状态 */
--gray-900: #212121  /* 主要文本 */
```

### 语义化颜色
```css
--text-primary: #212121    /* 主要文本 */
--text-secondary: #616161  /* 次要文本 */
--text-tertiary: #9E9E9E   /* 辅助文本 */
--bg-primary: #FFFFFF      /* 主背景 */
--bg-secondary: #F8FAFC    /* 次背景 */
```

## 📝 字体系统

### 字体家族
```css
--font-family-base: -apple-system, BlinkMacSystemFont, 'Segoe UI', 
                    'PingFang SC', 'Hiragino Sans GB', 
                    'Microsoft YaHei', sans-serif;
```

### 字体大小
```css
--text-xs: 12px    /* 辅助信息 */
--text-sm: 14px    /* 次要文本 */
--text-base: 16px  /* 正文 */
--text-lg: 18px    /* 小标题 */
--text-xl: 20px    /* 标题 */
--text-2xl: 24px   /* 大标题 */
--text-3xl: 30px   /* 页面标题 */
--text-4xl: 36px   /* 特大标题 */
```

### 字重
```css
--font-normal: 400    /* 正常 */
--font-medium: 500    /* 中等 */
--font-semibold: 600  /* 半粗 */
--font-bold: 700      /* 粗体 */
```

### 行高
```css
--leading-tight: 1.25    /* 紧凑 */
--leading-normal: 1.5    /* 正常 */
--leading-relaxed: 1.75  /* 宽松 */
```

## 📐 间距系统

基于 4px 的间距系统：

```css
--spacing-1: 4px
--spacing-2: 8px
--spacing-3: 12px
--spacing-4: 16px
--spacing-5: 20px
--spacing-6: 24px
--spacing-8: 32px
--spacing-10: 40px
--spacing-12: 48px
--spacing-16: 64px
--spacing-20: 80px
```

## 🔲 圆角系统

```css
--radius-sm: 4px    /* 小元素 */
--radius-md: 8px    /* 卡片、按钮 */
--radius-lg: 12px   /* 大卡片 */
--radius-xl: 16px   /* 模态框 */
--radius-full: 9999px  /* 圆形 */
```

## 🌑 阴影系统

```css
--shadow-sm: 0 1px 3px 0 rgba(0, 0, 0, 0.1)
--shadow-md: 0 4px 6px -1px rgba(0, 0, 0, 0.1)
--shadow-lg: 0 10px 15px -3px rgba(0, 0, 0, 0.1)
--shadow-xl: 0 20px 25px -5px rgba(0, 0, 0, 0.1)
```

## 🎬 动画系统

### 过渡时长
```css
--transition-fast: 150ms    /* 快速交互 */
--transition-base: 200ms    /* 标准交互 */
--transition-slow: 300ms    /* 复杂动画 */
```

### 缓动函数
```css
cubic-bezier(0.4, 0, 0.2, 1)  /* 标准缓动 */
```

## 🧩 组件规范

### 按钮

#### 尺寸
- **Small**: 高度 32px，padding 8px 16px
- **Medium**: 高度 40px，padding 12px 24px
- **Large**: 高度 48px，padding 16px 32px

#### 类型
- **Primary**: 主要操作按钮
- **Secondary**: 次要操作按钮
- **Outline**: 边框按钮
- **Ghost**: 幽灵按钮
- **Danger**: 危险操作按钮

#### 状态
- **Default**: 默认状态
- **Hover**: 悬停状态（颜色加深）
- **Active**: 按下状态
- **Disabled**: 禁用状态（透明度 50%）
- **Loading**: 加载状态（显示加载图标）

### 卡片

#### 基础样式
- 背景：白色
- 圆角：12px
- 内边距：24px
- 阴影：shadow-sm
- 悬停：shadow-md + translateY(-2px)

#### 变体
- **Default**: 标准卡片
- **Bordered**: 带边框卡片
- **Hover**: 可悬停卡片
- **Compact**: 紧凑卡片（padding: 16px）

### 表单

#### 输入框
- 高度：40px（large: 48px）
- 圆角：8px
- 边框：1px solid #E0E0E0
- 聚焦：2px solid #2196F3 + 阴影

#### 标签
- 字体大小：14px
- 字重：500
- 颜色：#212121
- 间距：8px（与输入框）

#### 错误状态
- 边框颜色：#F44336
- 错误文本：14px，#F44336
- 显示位置：输入框下方

### 徽章

#### 尺寸
- **Small**: 高度 20px，padding 4px 8px
- **Medium**: 高度 24px，padding 6px 12px

#### 类型
- **Primary**: 主要徽章
- **Success**: 成功徽章
- **Warning**: 警告徽章
- **Danger**: 危险徽章
- **Info**: 信息徽章

## 📱 响应式断点

```css
--breakpoint-xs: 375px   /* 小手机 */
--breakpoint-sm: 640px   /* 手机 */
--breakpoint-md: 768px   /* 平板 */
--breakpoint-lg: 1024px  /* 小桌面 */
--breakpoint-xl: 1280px  /* 桌面 */
--breakpoint-2xl: 1536px /* 大桌面 */
```

## 🎯 页面布局

### 登录页面
- **布局**: 左右分栏（装饰区 + 表单区）
- **装饰区**: 渐变背景 + 特性介绍
- **表单区**: 白色背景 + 用户类型选择 + 登录表单
- **响应式**: 小屏幕隐藏装饰区

### 患者端主页
- **布局**: 欢迎横幅 + 快捷功能 + 两栏内容
- **左栏**: 科室列表 + 健康资讯
- **右栏**: 我的预约 + 系统通知
- **响应式**: 小屏幕单栏布局

### 医生端工作台
- **布局**: 统计卡片 + 两栏内容
- **左栏**: 今日排班 + 待诊队列
- **右栏**: 快捷功能 + 今日数据 + 最近病历
- **响应式**: 小屏幕单栏布局

### 管理员后台
- **布局**: 欢迎区 + 统计卡片 + 两栏内容
- **左栏**: 预约趋势图 + 科室统计
- **右栏**: 快捷功能 + 系统通知 + 系统信息
- **响应式**: 小屏幕单栏布局

## ♿ 可访问性

### 对比度
- 正常文本：至少 4.5:1
- 大文本（18px+）：至少 3:1
- 图标和UI元素：至少 3:1

### 键盘导航
- 所有交互元素可通过 Tab 键访问
- 焦点状态清晰可见
- 支持 Enter/Space 键触发操作

### 屏幕阅读器
- 使用语义化 HTML
- 提供 aria-label 属性
- 表单元素关联 label

## 🚀 性能优化

### 图片
- 使用 WebP 格式
- 提供响应式图片（srcset）
- 懒加载非关键图片

### CSS
- 使用 CSS 变量
- 避免深层嵌套
- 使用 transform 和 opacity 做动画

### JavaScript
- 按需加载组件
- 防抖和节流
- 虚拟滚动长列表

## 📦 文件结构

```
frontend/src/styles/
├── design-system.css   # 设计系统变量和基础样式
├── components.css      # 组件样式库
└── common.scss         # 通用样式
```

## 🔧 使用方法

### 引入设计系统

```javascript
// main.js
import '@/styles/design-system.css'
import '@/styles/components.css'
```

### 使用 CSS 变量

```css
.my-component {
  color: var(--text-primary);
  background: var(--bg-primary);
  padding: var(--spacing-4);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  transition: all var(--transition-base);
}
```

### 使用组件类

```html
<button class="btn btn-primary btn-lg">
  登录
</button>

<div class="card card-hover">
  <h3>卡片标题</h3>
  <p>卡片内容</p>
</div>
```

## 📝 设计检查清单

在发布前检查：

- [ ] 所有文本对比度符合 WCAG AA 标准
- [ ] 所有交互元素有明确的悬停和焦点状态
- [ ] 表单有清晰的标签和错误提示
- [ ] 响应式布局在各种屏幕尺寸下正常工作
- [ ] 动画流畅且不超过 300ms
- [ ] 加载状态有明确的反馈
- [ ] 空状态有友好的提示
- [ ] 图标使用 SVG 而非 emoji
- [ ] 颜色使用语义化变量而非硬编码

## 🎓 最佳实践

### DO ✅
- 使用设计系统中定义的变量
- 保持组件的一致性
- 提供清晰的用户反馈
- 优先考虑可访问性
- 测试响应式布局

### DON'T ❌
- 不要硬编码颜色值
- 不要使用 emoji 作为功能图标
- 不要忽略加载和错误状态
- 不要使用过长的动画
- 不要忽略键盘导航

## 📚 参考资源

- [Material Design](https://material.io/design)
- [WCAG 2.1](https://www.w3.org/WAI/WCAG21/quickref/)
- [Element Plus](https://element-plus.org/)
- [Tailwind CSS](https://tailwindcss.com/)

---

**版本**: 1.0.0  
**最后更新**: 2024-03-15  
**维护者**: 开发团队
