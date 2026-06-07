# 安全审计对话记录

## 日期
2026-06-07

## 审计目标
- Oss.java 文件上传安全审计与加固
- AdminController 与 StoreServiceImpl 调用链审计
- SSRF 风险防护

---

## 一、代码安全风险分析

### 1. Oss.java 风险点
- **硬编码密钥**：`accessKeyId` 和 `accessKeySecret` 明文硬编码
- **扩展名校验不足**：仅简单截取后缀，无白名单校验，存在伪装扩展名风险
- **无 Content-Type 校验**：依赖客户端传入的 Content-Type，可被伪造
- **无魔数校验**：未检查文件真实内容，可上传伪装扩展名的恶意文件
- **无文件大小限制**：可能导致拒绝服务或存储滥用
- **目录穿越风险**：原始文件名未校验

### 2. AdminServerImpl 风险点
- **skinImg/skillImg URL 无校验**：用户可控的 URL 直接存入数据库，存在潜在 SSRF 风险
- **代码逻辑 Bug**：`updateSkin` 中将 `skinImg` 错误赋值给 `skinName`

---

## 二、修复内容

### 1. Oss.java 修复
- 添加扩展名白名单（jpg/jpeg/png/gif/bmp/webp）
- 添加 MIME 类型白名单校验
- 添加魔数校验（检查文件头真实内容）
- 限制单文件最大 5MB
- 校验文件名禁止包含 `..`、`/`、`\`，防止目录穿越
- 密钥改为从环境变量读取
- 添加 `ossClient.shutdown()` 释放资源

### 2. AdminServerImpl 修复
- 添加 URL 域名白名单（仅允许阿里云 OSS 域名）
- 仅允许 http/https 协议
- 修复 `updateSkin` 中的变量赋值 Bug
- 在 createSkin、createSkill、updateSkin、updateSkill 中添加 URL 校验

---

## 三、渗透自测清单

### 🔴 高风险测试项

| # | 测试场景 | 测试方法 | 预期结果 |
|---|---------|---------|---------|
| 1 | 伪装扩展名上传 | 将 `shell.php` 重命名为 `shell.jpg` 上传 | 上传失败，提示"文件内容与扩展名不匹配" |
| 2 | 魔数绕过测试 | 构造文件：前 8 字节为 PNG 魔数，后续为 PHP 代码，命名为 `test.png` | 上传失败 |
| 3 | 目录穿越文件名 | 文件名设为 `../../../etc/passwd.jpg` | 上传失败，提示"文件名包含非法字符" |
| 4 | 超大文件上传 | 上传 > 5MB 的图片 | 上传失败，提示"文件大小不能超过5MB" |
| 5 | SSRF - 内网探测 | 创建皮肤时传入 `skinImg=http://127.0.0.1:6379` | 保存失败，提示"图片URL不合法" |
| 6 | SSRF - 非白名单域名 | 传入 `skinImg=https://attacker.com/malicious.jpg` | 保存失败，提示"图片URL不合法" |
| 7 | SSRF - file 协议 | 传入 `skinImg=file:///etc/passwd` | 保存失败，协议校验不通过 |

### 🟡 中风险测试项

| # | 测试场景 | 测试方法 | 预期结果 |
|---|---------|---------|---------|
| 8 | MIME 类型伪造 | 修改请求头 Content-Type 为 image/jpeg，实际内容为 txt | 上传失败，魔数校验不匹配 |
| 9 | 空文件上传 | 上传 0 字节文件 | 上传失败，提示"文件不能为空" |
| 10 | 无扩展名文件 | 上传名为 `test` 无后缀的文件 | 上传失败，提示"文件名无效" |
| 11 | SQL 注入 skinImg | 传入 `skinImg=test' OR '1'='1` | URL 解析失败，白名单校验不通过 |
| 12 | XSS 在 skinImg | 传入 `skinImg=javascript:alert(1)` | URL 解析失败，协议校验不通过 |

### 🟢 业务功能验证

| # | 测试场景 | 测试方法 | 预期结果 |
|---|---------|---------|---------|
| 13 | 正常图片上传 | 上传真实的 jpg/png/gif 文件 | 上传成功，返回 OSS URL |
| 14 | 正常创建皮肤 | 使用本地上传返回的 OSS URL 创建皮肤 | 创建成功 |
| 15 | 正常更新皮肤 | 使用合法 OSS URL 更新皮肤信息 | 更新成功 |
| 16 | 正常创建技能 | 使用合法 OSS URL 创建技能 | 创建成功 |

---

## 四、额外建议

1. **密钥管理**：建议将 OSS 密钥彻底移出代码，配置在 `application.properties` 或使用配置中心
2. **HTTPS 强制**：建议将 `ALLOWED_PROTOCOLS` 改为仅允许 `https`
3. **日志审计**：建议添加文件上传和 URL 校验的失败日志，便于安全事件追溯
4. **文件重命名**：当前已使用时间戳命名，建议加入随机字符串降低可预测性
5. **CORS 配置**：检查 OSS bucket 的 CORS 配置，限制来源域名

---

## 五、修改的文件

- [Oss.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-20/backendcloud/backend/src/main/java/com/myweb/backend/utils/Oss.java)
- [AdminServerImpl.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-060/JY-060-20/backendcloud/backend/src/main/java/com/myweb/backend/service/impl/admin/AdminServerImpl.java)
