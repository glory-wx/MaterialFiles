基于 Material Files v1.7.5 的 SMB3 加密兼容测试版，非上游官方发行版。

- 启用 SMBJ 自带的 SMB3 数据加密配置，适配要求加密的 Samba 共享。
- 独立包名 `me.zhanghai.android.files.smb3`，应用名 Material Files SMB3，可与原版共存。
- 使用本分支独立签名；后续版本应继续使用同一密钥。
- 移除 NONFREE Firebase 初始化及依赖。
- GitHub Actions 在隔离的强制加密 Samba 上验证原配置拒绝访问、修复配置能列目录及读写、删除文件，并构建和校验 APK。

安装 APK 后，在新应用内重新添加 SMB 服务器。端口为 445，路径填写共享名称（不要填服务器磁盘路径），使用现有 SMB 用户名和密码。原版保存的连接不会自动迁移。

此构建尚需在实际安卓手机和路由器上验证。先用普通测试文件检查浏览、下载和上传；服务器继续保持 SMB3 和强制加密。

完整源码及构建流程位于本仓库的 fix/smb3-encryption 分支。SHA256SUMS.txt 可核验 APK 下载完整性。
