# 多模态数据融合智能监测系统

## 技术栈
- 前端：React + TypeScript + Ant Design + ECharts
- 后端：Spring Boot + Spring Security + JPA
- 数据库：MySQL 8
- 部署：Docker Compose

## 启动方式
1. 确保 Docker Desktop 已启动
2. 在项目根目录执行 `docker compose up --build`
3. 打开浏览器访问：
- 前端：http://localhost:3000
- 后端接口文档：http://localhost:8080/swagger-ui.html
- 数据库：`localhost:3307`

## 测试账号
- 管理员：`admin / Admin@123456`
- 运营员：`operator / Operator@123456`

## 说明
- 项目启动后会自动初始化角色、用户、演示记录和告警数据
- 所有页面文案均为中文
- 删除操作使用自定义确认弹窗，不使用浏览器默认提示
