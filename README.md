# Social Communication Assessment (SCA)

基于 AI 的社交沟通评估系统，通过大语言模型分析人物文本，自动生成人物画像与性格分析报告。

---

## 项目结构

```
SocialCommunicationAssessment/
├── frontend/                         # Vue 3 共享前端（TypeScript + Element Plus）
│   └── src/
│       ├── api/                      # API 客户端（按模块分目录）
│       │   └── character-portrait/   # personApi / analysisApi / documentApi
│       ├── components/common/        # 共享组件（Header/Footer/Loading）
│       ├── router/                   # Vue Router（按模块分路由）
│       ├── stores/                   # Pinia 状态管理（按模块分目录）
│       ├── types/                    # TypeScript 类型定义（对齐后端 VO/DTO）
│       └── views/                    # 页面组件（按模块分目录）
│           ├── home/                 # 首页 / 404
│           └── character-portrait/   # 创建画像 / 详情 / 分析 / 历史
├── backend/                          # Maven 多模块后端
│   ├── pom.xml                       # 父 POM (Spring Boot 3.2.5, Java 17)
│   ├── backend-common/               # 公共模块：配置、异常、工具类
│   │   └── src/main/java/com/sca/common/
│   │       ├── config/               # CorsConfig, LlmConfig, SwaggerConfig
│   │       ├── constant/             # ApiConstant (API_PREFIX=/api/v1), FileConstant
│   │       ├── exception/            # BusinessException, ErrorCode, GlobalExceptionHandler
│   │       ├── model/                # ApiResponse 统一响应
│   │       └── util/                 # FileUtil, JsonUtil, DateUtil
│   └── backend-character-portrait/   # 人物画像模块（Spring Boot 启动入口）
│       └── src/main/java/com/sca/portrait/
│           ├── config/               # FileStorageConfig
│           ├── controller/           # REST 控制器
│           ├── model/                # dto / entity / vo
│           ├── repository/           # JSON 文件存储仓储
│           └── service/              # 服务接口 + impl 实现
├── CharacterPortrait/                # 功能文档 + 运行时数据
│   ├── 说明文档/                      # 项目文档
│   └── data/                         # 运行时 JSON 数据（不入库）
│       ├── persons/                  # 人物画像数据
│       ├── analyses/                 # 分析结果数据
│       └── uploads/                  # 上传文档存储
├── 修改记录/                          # 修改记录存档
├── 人物画像软件项目计划书.md
├── .gitignore
└── README.md
```

---

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| 前端框架 | Vue 3 + TypeScript | 3.5 |
| UI 组件库 | Element Plus | 2.14 |
| 状态管理 | Pinia | 3.0 |
| 路由 | Vue Router | 4.6 |
| HTTP 客户端 | Axios | 1.16 |
| 构建工具 | Vite | 8.0 |
| 后端语言 | Java | 17 |
| 后端框架 | Spring Boot | 3.2.5 |
| 后端构建 | Maven | 3.x |
| API 文档 | SpringDoc OpenAPI | 2.5.0 |
| 文件检测 | Apache Tika | 2.9.2 |
| 文档处理 | Apache POI | 5.2.5 |

---

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 22+

### 启动后端

```bash
cd backend
mvn clean compile
mvn spring-boot:run -pl backend-character-portrait
```

启动后访问：
- API 服务：`http://localhost:8080`
- Swagger UI：`http://localhost:8080/swagger-ui.html`

### 启动前端

```bash
cd frontend
npm install
npm run dev
```

启动后访问：`http://localhost:5173`（Vite 自动代理 `/api` 到后端 `8080`）

### 配置说明

**后端配置** `backend/backend-character-portrait/src/main/resources/application.yml`：

```yaml
# CORS 跨域（生产环境改为实际域名）
app:
  cors:
    allowed-origins: http://localhost:5173

# LLM 模型（部署后填写）
llm:
  provider: ollama
  base-url: http://192.168.x.x:11434
  model: qwen2.5
```

**前端代理配置** `frontend/vite.config.ts`：

```ts
server: {
  proxy: {
    '/api': { target: 'http://localhost:8080', changeOrigin: true }
  }
}
```

---

## API 接口概览

> 所有接口前缀：`/api/v1`（由 `ApiConstant.API_PREFIX` 定义）

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 人物画像 | `POST` | `/api/v1/persons` | 创建人物画像 |
| 人物画像 | `GET` | `/api/v1/persons` | 查询画像列表（keyword + 分页） |
| 人物画像 | `GET` | `/api/v1/persons/{id}` | 查询画像详情 |
| 人物画像 | `PUT` | `/api/v1/persons/{id}` | 更新画像 |
| 人物画像 | `DELETE` | `/api/v1/persons/{id}` | 删除画像 |
| 分析评价 | `POST` | `/api/v1/analyses/persons/{personId}` | 生成分析评价 |
| 分析评价 | `GET` | `/api/v1/analyses/{analysisId}` | 按分析ID查询 |
| 分析评价 | `GET` | `/api/v1/analyses/persons/{personId}` | 按人物ID查询 |
| 文档管理 | `POST` | `/api/v1/documents/upload` | 上传文档 |
| 文档管理 | `GET` | `/api/v1/documents/{documentId}/content` | 获取文档内容 |
| 文档管理 | `DELETE` | `/api/v1/documents/{documentId}` | 删除文档 |

### 统一响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": { ... },
  "timestamp": 1717200000000
}
```

## 页面路由

| 路径 | 页面 | 说明 |
|------|------|------|
| `/` | 首页 | 平台介绍 + 快捷入口 |
| `/character-portrait/create` | 创建人物画像 | 文字输入 + 文档上传 |
| `/character-portrait/detail/:id` | 画像详情 | 四维度展示 + 综合概述 |
| `/character-portrait/analysis/:personId` | 个性分析 | 大五人格 + 行为模式 + 价值观念 |
| `/character-portrait/history` | 历史记录 | 搜索 + 分页 + 删除 |

---

## 安全策略

- **文件上传**：四层校验链（扩展名 → Tika MIME 检测 → 白名单匹配 → 落盘二次确认）
- **CORS**：配置驱动来源列表，禁止通配符 + 凭证组合
- **路径遍历**：`FileStorageConfig.resolveSecure()` 拦截目录穿越攻击
- **文件名过滤**：`FileUtil.extractSafeFilename()` 剥离路径分隔符

---

## 修改记录

| 日期 | 内容 | 文件 |
|------|------|------|
| 2026-06-01 | 前端代码审查修复（import 路径、分页、死代码清理） | `修改记录/2026-06-01-前端代码审查修复.md` |
| 2026-06-01 | 前端脚手架搭建（Vue 3 + TS + Element Plus） | `修改记录/2026-06-01-前端脚手架搭建.md` |
