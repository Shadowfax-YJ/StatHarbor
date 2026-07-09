# StatHarbor

StatHarbor 是一个轻量级通用数据收集系统，当前优先面向游戏自动化统计数据采集场景。

## 文档

- [MVP 设计草稿](docs/StatHarbor_MVP_Design.md)

## Docker 镜像

本仓库只负责构建 StatHarbor 后端应用镜像。部署编排、Nginx、MySQL、Redis 等运行时资源应放在单独的部署仓库中管理。

本地构建镜像：

```bash
docker build -t statharbor-backend:local .
```

容器默认使用 `docker` profile，监听 `10010` 端口。运行时需要由部署环境提供 MySQL 和 Redis 配置，其中 `SPRING_DATASOURCE_PASSWORD` 必须显式设置：

```bash
docker run --rm -p 10010:10010 \
  -e SPRING_DATASOURCE_URL='jdbc:mysql://mysql:3306/statharbor?serverTimezone=GMT%2B8&characterEncoding=utf-8&useSSL=false&rewriteBatchedStatements=true&allowPublicKeyRetrieval=true' \
  -e SPRING_DATASOURCE_USERNAME='statharbor' \
  -e SPRING_DATASOURCE_PASSWORD='change-me' \
  -e SPRING_DATA_REDIS_HOST='redis' \
  statharbor-backend:local
```

## CI/CD

本仓库只验证和产出后端应用，不执行服务器部署。分支触发规则如下：

- 任意名称的分支 push：后端相关文件变化时执行 workflow 静态检查、Maven 测试、校验和打包。
- 任意 PR：执行 workflow 静态检查、Maven 校验，并验证 Docker 镜像能够构建，不限制源分支或目标分支名称。
- `dev` 或 `main` push：验证成功后保留 14 天的后端 JAR artifact，并将同一提交的镜像发布到 TCR。
- 镜像发布：自动发布依赖 CI 验证成功，也可以手动触发；两种方式都不会执行服务器部署。

仅修改文档等不影响构建的文件不会触发分支 push CI，但 PR 始终会运行完整检查，避免 Required Check 因路径过滤而卡住。Nginx、MySQL、Redis、Docker Compose 和真正的部署流程由独立部署仓库管理。

## 镜像发布

先在仓库的 `Settings > Secrets and variables > Actions` 中配置：

- Variables：
  - `TCR_REGISTRY`：TCR 域名，不包含 `https://`。
  - `TCR_NAMESPACE`：TCR 命名空间。
  - `TCR_IMAGE_NAME`：TCR 镜像仓库名称，例如 `statharbor-backend`。
- Secrets：
  - `TCR_USERNAME`：TCR 登录用户名。
  - `TCR_PASSWORD`：TCR 登录密码。

`main` 或 `dev` 的后端相关代码发生 push，并且 CI 验证成功后会自动发布：

- `main` push：推送 `main` 和 `main-<12位commit sha>`。
- `dev` push：推送 `dev` 和 `dev-<12位commit sha>`。

也可以在 GitHub Actions 中手动运行 `Publish Backend Image`，选择要构建的 `main` 或 `dev` 分支，并输入 `image_tag`，例如 `v0.1.0`。手动发布会推送该版本标签以及对应的 `<source_branch>-<12位commit sha>` 固定标签。TCR 用户名和密码都不会进入 `workflow_dispatch` 输入或运行事件数据。

## 分支保护

workflow 合并到默认分支后，应为 `main` 和 `dev` 配置 GitHub Ruleset：要求通过 PR 合并、要求 `Verify and package` 与 `Validate Docker image build` 检查通过，并禁止 force push。`dev` 分支创建后再为其启用相同规则。

部署仓库的 `docker-compose.yml` 应引用固定版本镜像，例如：

```yaml
services:
  backend:
    image: ccr.ccs.tencentyun.com/<namespace>/statharbor-backend:main-<12位commit sha>
```
