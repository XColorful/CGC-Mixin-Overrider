# 测试清单（TESTING）

> 本文件只列出**你可以手动在游戏中验证**的项目；日志、编译与 Mixin 注入等由 Agent 检查，不列在这里。
> 本文件只保留待验证项：`- [ ]` 待测试，`- [!]` 未通过（在条目下补充现象）；已测试通过的项目移出并记录在 [docs/branches/feat/bukkit-integration.md](docs/branches/feat/bukkit-integration.md)。
> 分支处理记录、提交记录与审查状态见同一分支文档。

## 调试指令

服务端指令需要权限等级 2：

| 指令 | 用途 |
| --- | --- |
| `/cgcmoverrider debug status` | 输出 Bukkit / MythicMobs / PlaceholderAPI 探测与可用状态，并以 `[cgcmoverrider-debug]` 写入日志 |

## 手动测试

### F34 Bukkit / MythicMobs / PlaceholderAPI 集成（本次提交）

> 当前分支仅完成编译与重混淆验证，**未进行游戏内或 Bukkit 混合端运行时测试**。
> `callSkill` / `setPlaceholders` 尚未接入 F14/F24 玩法入口，本清单仅能通过状态指令验证探测与可用性。

- [ ] 纯 Forge 服务端启动并执行 `/cgcmoverrider debug status`：输出 `bukkit=false`、`mythicMobs=false`、`placeholderAPI=false`（Usable 同为 false），日志出现 `[cgcmoverrider-debug]`，无异常/崩溃
- [ ] 纯 Forge 客户端与服务端正常启动，无 Bukkit 相关 `ClassNotFoundException` / `LinkageError` 崩溃
- [ ] 混合端（如 Mohist/Arclight，未装 MythicMobs/PlaceholderAPI）执行 status：`bukkit=true`，其余 `false`，无异常
- [ ] 混合端安装并启用 MythicMobs 后执行 status：`mythicMobs=true` 且 `mythicMobsUsable=true`；禁用/卸载插件后恢复 `false` 或优雅降级且不影响服务端
- [ ] 混合端安装并启用 PlaceholderAPI 后执行 status：`placeholderAPI=true` 且 `placeholderAPIUsable=true`；禁用/卸载插件后恢复 `false` 或优雅降级且不影响服务端
