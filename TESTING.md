# 测试清单（TESTING）

> 本文件只列出**你可以手动在游戏中验证**的项目；日志、编译与 Mixin 注入等由 Agent 检查，不列在这里。
> 本文件只保留待验证项：`- [ ]` 待测试，`- [!]` 未通过（在条目下补充现象）；已测试通过的项目移出并记录在 [docs/branches/feat/bukkit-integration.md](docs/branches/feat/bukkit-integration.md)。
> 分支处理记录、提交记录与审查状态见同一分支文档。
> 2026-12-24：纯 Forge 启动与状态指令已从日志验证并归档；混合端插件集成测试暂时搁置。

## 调试指令

服务端指令需要权限等级 2：

| 指令 | 用途 |
| --- | --- |
| `/cgcmoverrider debug status` | 输出 Bukkit / MythicMobs / PlaceholderAPI 探测与可用状态，并以 `[cgcmoverrider-debug]` 写入日志 |

## 搁置测试

### F34 混合端插件集成（暂时搁置）

> 需要 Bukkit 混合端（Mohist/Arclight）与 MythicMobs / PlaceholderAPI 插件环境；待后续 F14/F24 接入实际触发点后再测。
> `callSkill` / `setPlaceholders` 尚未接入玩法入口，目前只能通过状态指令验证探测与可用性。

- [ ] 混合端（如 Mohist/Arclight，未装 MythicMobs/PlaceholderAPI）执行 status：`bukkit=true`，其余 `false`，无异常
- [ ] 混合端安装并启用 MythicMobs 后执行 status：`mythicMobs=true` 且 `mythicMobsUsable=true`；禁用/卸载插件后恢复 `false` 或优雅降级且不影响服务端
- [ ] 混合端安装并启用 PlaceholderAPI 后执行 status：`placeholderAPI=true` 且 `placeholderAPIUsable=true`；禁用/卸载插件后恢复 `false` 或优雅降级且不影响服务端
