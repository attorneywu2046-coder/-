# 上海市振兴律师事务所 · 案件管理 Android App

本工程为可直接编译生成 APK 的 Android Kotlin + Jetpack Compose 工程，内置海商海事案件 6 阶看板及审限、开庭、保全续封三色预警提醒。

## 方式一：GitHub Actions 云端一键打包 APK（无需本地安装 Android Studio）
1. 在 GitHub 创建一个新仓库，将本压缩包解压后的**所有文件**（注意保留 `.github/workflows/build-apk.yml`）上传/推送到 `main` 分支。
2. 打开仓库顶部的 **Actions** 标签页，等待 **Build Zhenxing Law Android APK** 运行完成（约 3~5 分钟）。
3. 点击该次运行记录，在底部 **Artifacts** 区域下载 `ZhenxingLawCaseManager-debug-apk`，解压即可得到可安装的 `app-debug.apk`。

## 方式二：本地 Android Studio 打包
1. 使用 Android Studio（推荐 Hedgehog 或更新版本）打开解压后的工程目录。
2. 等待 Gradle Sync 完成后，点击顶部菜单 **Build → Build Bundle(s) / APK(s) → Build APK(s)**。
3. 编译完成后点击弹窗中的 `locate`，即可在 `app/build/outputs/apk/debug/app-debug.apk` 获取安装包。
