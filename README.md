<div align="center">

<img src="imgs/icon.webp" width="160" height="160" style="display: block; margin: 0 auto;" alt="icon" />

# HyperCeiler

### HyperOS 4.x 简体中文版

</div>


## 安装与测试

本仓库的 [dev 分支](https://github.com/zeroedx/HyperCeiler/tree/dev) 面向 **Android 17（API 37）及以上、HyperOS 4.x、arm64-v8a** 设备，仅提供简体中文。部分功能仍在适配中。

1. 打开 [GitHub Actions](https://github.com/zeroedx/HyperCeiler/actions/workflows/ci_build.yml?query=branch%3Adev)，选择最近一次成功的 `dev` 构建，在 Artifacts 中下载 APK。
2. 如已安装其他签名的同包名版本，请先备份设置。Android 无法直接覆盖安装签名不同的应用。
3. 安装后在 LSPosed 中启用 HyperCeiler，确认作用域，再在应用内逐项开启功能并重启相应作用域。重启作用域需要 Root 权限。
4. 反馈问题时请附上构建文件名、设备型号、完整系统版本、复现步骤和相关日志。分享前请先移除日志中的个人信息。

每次推送到 `dev` 都会构建签名的正式版（Release）。工作流检查签名、最低 SDK 和 APK 中的原生库架构，校验通过后只上传一个 `HyperCeiler-版本号-arm64-v8a.apk`。维护者可在真机验收后直接发布同一个文件，工作流不会自动发布。

版本名采用 `4.月份.提交总数`。其中 `4` 代表本分支只适配 HyperOS 4，月份按北京时间的构建日期计算，提交总数取自 `git rev-list --count HEAD`，包含继承的历史记录。请使用完整 Git 历史构建。

## 支持上游项目

您可以在 [此处](https://www.sevtinge.com/donation) 捐赠以支持上游开发。


## 作用域包含的应用

<details>
    <summary>点击展开折叠的内容</summary>

| 应用名                | 包名                                 |
|:-------------------|:-----------------------------------|
| 系统框架               | system                             |
| 系统界面               | com.android.systemui               |
| 系统桌面               | com.miui.home                      |
| 系统更新               | com.android.updater                |
| Joyose             | com.xiaomi.joyose                  |
| 小米设置               | com.xiaomi.misettings              |
| 安全服务 (手机管家、平板管家)   | com.miui.securitycenter            |
| 壁纸                 | com.miui.miwallpaper               |
| 传送门                | com.miui.contentextension          |
| 弹幕通知               | com.xiaomi.barrage                 |
| 电话                 | com.android.incallui               |
| 电话服务               | com.android.phone                  |
| 电量与性能              | com.miui.powerkeeper               |
| 短信                 | com.android.mms                    |
| 截屏                 | com.miui.screenshot                |
| 日历                 | com.android.calendar               |
| 笔记                 | com.miui.notes                     |
| 浏览器                | com.android.browser                |
| 鲁班（MTB）            | com.xiaomi.mtb                     |
| 屏幕录制               | com.miui.screenrecorder            |
| 权限管理服务             | com.lbe.security.miui              |
| 设置                 | com.android.settings               |
| 搜狗输入法小米版           | com.sohu.inputmethod.sogou.xiaomi  |
| 天气                 | com.miui.weather2                  |
| 互联互通服务 (投屏)        | com.milink.service                 |
| 外部存储设备             | com.android.externalstorage        |
| 息屏与锁屏编辑 (万象息屏)     | com.miui.aod                       |
| 文件管理               | com.android.fileexplorer           |
| 系统服务组件             | com.miui.securityadd               |
| 下载管理               | com.android.providers.downloads.ui |
| 下载管理程序             | com.android.providers.downloads    |
| 相册                 | com.miui.gallery                   |
| 小米创作               | com.miui.creation                  |
| 小米互传               | com.miui.mishare.connectivity      |
| 小米相册-编辑            | com.miui.mediaeditor               |
| 小米云服务              | com.miui.cloudservice              |
| 小米智能卡              | com.miui.tsmclient                 |
| 小米钱包                | com.mipay.wallet                   |
| 讯飞输入法小米版           | com.iflytek.inputmethod.miui       |
| 应用包管理组件            | com.miui.packageinstaller          |
| 应用商店               | com.xiaomi.market                  |
| 智能助理               | com.miui.personalassistant         |
| 主题商店 (主题壁纸、壁纸与个性化) | com.android.thememanager           |
| 系统安全组件             | com.miui.guardprovider             |
| 相机                 | com.android.camera                 |
| 小爱翻译               | com.xiaomi.aiasst.vision           |
| 小米澎湃 AI 引擎         | com.xiaomi.aicr                    |
| 小爱视觉               | com.xiaomi.scanner                 |
| NFC 服务             | com.android.nfc                    |
| 音质音效               | com.miui.misound                   |
| 备份                 | com.miui.backup                    |
| 小米换机               | com.miui.huanji                    |
| MiTrustService     | com.xiaomi.trustservice            |
| HTML 查看器           | com.android.htmlviewer             |
| 通话管理               | com.android.server.telecom         |
| 万能遥控               | com.duokan.phone.remotecontroller  |
| Analytics          | com.miui.analytics                 |
| 小米社区               | com.xiaomi.vipaccount              |
| 语音唤醒               | com.miui.voicetrigger              |
| 录音机                | com.android.soundrecorder          |
| LPA                | com.miui.euicc                     |
| 小米SIM卡激活服务         | com.xiaomi.simactivate.service     |
| 跨屏协同服务             | com.xiaomi.mirror                  |
| 通讯录与拨号             | com.android.contacts               |
| 照片和视频              | com.android.photopicker            |
| 全局搜索               | com.android.quicksearchbox         |
| MI FIDO            | com.fido.asm                       |
| Google             | com.google.android.googlequicksearchbox |
| 小米运动健康             | com.mi.health                      |
| 密码管理               | com.miui.passwords                 |
| 剪贴板与常用语            | com.miui.phrase                    |
| CarWith            | com.miui.carlink                   |
| 超级小爱               | com.miui.voiceassist               |
| 系统界面组件             | miui.systemui.plugin               |
| 小米服务框架             | com.xiaomi.xmsf                    |

</details>

> 与 LSPosed 中推荐的作用域相同


## 感谢

本分支基于 [ReChronoRain/HyperCeiler](https://github.com/ReChronoRain/HyperCeiler) 继续开发，感谢原作者、贡献者和简体中文翻译者。


> HyperCeiler 使用了以下开源项目的部分或全部内容，感谢这些项目的开发者提供的大力支持（排名顺序不分先后）。

- [「Accompanist」 by Android Open Source Project, Google Inc.](https://google.github.io/accompanist)
- [「Android」 by Android Open Source Project, Google Inc.](https://source.android.google.cn/license)
- [「AndroidHiddenApiBypass」 by LSPosed](https://github.com/LSPosed/AndroidHiddenApiBypass)
- [「AndroidX」 by Android Open Source Project, Google Inc.](https://github.com/androidx/androidx)
- [「AntiAntiDefraud」 by MinaMichita](https://github.com/MinaMichita/AntiAntiDefraud)
- [「AOSP Package Installer」 by tehcneko](https://github.com/Xposed-Modules-Repo/io.github.tehcneko.hyperos.aospinstaller)
- [「AppIconLoader」 by zhanghai](https://github.com/zhanghai/AppIconLoader)
- [「AutoNFC」 by GSWXXN](https://github.com/GSWXXN/AutoNFC)
- [「AutoSEffSwitch」 by HChenX](https://github.com/HChenX/AutoSEffSwitch)
- [「BypassSignCheck」 by Weverses](https://github.com/Weverses/BypassSignCheck)
- [「ClipboardList」 by HChenX](https://github.com/HChenX/ClipboardList)
- [「CorePatch」 by LSPosed](https://github.com/LSPosed/CorePatch)
- [「CustoMIUIzer」 by MonwF](https://github.com/MonwF/customiuizer)
- [「CustoMIUIzerMod」 by liyafe1997](https://github.com/liyafe1997/CustoMIUIzerMod)
- [「DexKit」 by LuckyPray](https://github.com/LuckyPray/DexKit)
- [「Disable app link verify」 by tehcneko](https://github.com/Xposed-Modules-Repo/io.github.tehcneko.applinkverify)
- [「DisableFlagSecure」 by LSPosed](https://github.com/LSPosed/DisableFlagSecure)
- [「DisableLogRequest」 by QueallyTech](https://github.com/QueallyTech/DisableLogRequest)
- [「EzHookTool」 by lingqiqi5211](https://github.com/lingqiqi5211/EzHookTool)
- [「EzXHelper」 by KyuubiRan](https://github.com/KyuubiRan/EzXHelper)
- [「fcmfix」 by kooritea](https://github.com/kooritea/fcmfix)
- [「FixMiuiMediaControlPanel」 by qqlittleice](https://github.com/qqlittleice/FixMiuiMediaControlPanel)
- [「FocusNotifLyric」 by wuyou-123](https://github.com/wuyou-123/FocusNotifLyric)
- [「ForegroundPin」 by HChenX](https://github.com/HChenX/ForegroundPin)
- [「FuckNFC」 by xiaowine](https://github.com/xiaowine/FuckNFC)
- [「FuckUnknownSourcesRestrictions」 by weixiansen574](https://github.com/weixiansen574/FuckUnknownSourcesRestrictions)
- [「Gson」 by Android Open Source Project, Google Inc.](https://github.com/google/gson)
- [「HiddenApiRefinePlugin」 by RikkaApps](https://github.com/RikkaApps/HiddenApiRefinePlugin)
- [「HideMiuiClipboardDialog」 by zerorooot](https://github.com/zerorooot/HideMiuiClipboardDialog)
- [「HookTool」 by HChenX](https://github.com/HChenX/HookTool)
- [「HyperFocusApi」 by ghhccghk](https://github.com/ghhccghk/HyperFocusApi)
- [「HyperOS_FCM_Live」 by Howard20181](https://github.com/Howard20181/HyperOS_FCM_Live)
- [「HyperOSXXL」 by YuKongA](https://github.com/YuKongA/HyperOS_XXL)
- [「HyperSmartCharge」 by buffcow](https://github.com/buffcow/HyperSmartCharge)
- [「HyperStar」 by YunZiA](https://github.com/YunZiA/HyperStar)
- [「HyperStar2.0」 by YunZiA](https://github.com/YunZiA/HyperStar2.0)
- [「Kotlin」 by JetBrains](https://github.com/JetBrains/kotlin)
- [「libsu」 by topjohnwu](https://github.com/topjohnwu/libsu)
- [「libxposed」 by libxposed](https://github.com/libxposed/api)
- [「LSParanoid」 by LSPosed](https://github.com/LSPosed/LSParanoid)
- [「LunarCalendar」 by wolfhong](https://github.com/wolfhong/LunarCalendar)
- [「MaxFreeForm」 by YifePlayte](https://github.com/YifePlayte/MaxFreeForm)
- [「MediaControl-BlurBg」 by YuKongA](https://github.com/YuKongA/MediaControl-BlurBg)
- [「MediaControlOpt」 by YuKongA](https://github.com/YuKongA/MediaControlOpt)
- [「Mi_AOSP_IME」 by Howard20181](https://github.com/Howard20181/Mi_AOSP_IME)
- [「MiCTS」 by parallelcc](https://github.com/parallelcc/MiCTS)
- [「MIUI Extra」 by Art-Chen](https://github.com/Art-Chen/MIUI-Extra-YukiAPI)
- [「MIUI IME Unlock」 by RC1844](https://github.com/RC1844/MIUI_IME_Unlock)
- [「MIUI NoGuard」 by gykkuo](https://github.com/gykkuo/MIUI_NoGuard)
- [「MIUI 通知修复」 by tehcneko](https://github.com/Xposed-Modules-Repo/io.github.tehcneko.miuinotificationfix)
- [「MiuiBackGestureHook」 by wxxsfxyzm](https://github.com/wxxsfxyzm/MiuiBackGestureHook)
- [「MiuiFeature」 by MoralNorm](https://github.com/moralnorm/miui_feature)
- [「MiuiHomeR」 by qqlittleice](https://github.com/qqlittleice/MiuiHome_R)
- [「MIUIQOL」 by chsbuffer](https://github.com/chsbuffer/MIUIQOL)
- [「MiuiXXL」 by Wine-Network](https://github.com/Wine-Network/Miui_XXL)
- [「ModemPro」 by Weverse](https://github.com/Weverses/ModemPro)
- [「NoStorageRestrict」 by DanGLES3](https://github.com/Xposed-Modules-Repo/com.github.dan.nostoragerestrict)
- [「PinningApp」 by HChenX](https://github.com/HChenX/PinningApp)
- [「PortalHook」 by Haocen2004](https://github.com/Haocen2004/PortalHook)
- [「QAuxiliary」 by cinit](https://github.com/cinit/QAuxiliary)
- [「RemoveMiuiSystemSelfProtection」 by gfbjngjibn](https://github.com/gfbjngjibn/RemoveMiuiSystemSelfProtection)
- [「SetoHook」 by SetoSkins](https://github.com/SetoSkins/SetoHook)
- [「SettingsDontThroughTheList」 by weixiansen574](https://github.com/weixiansen574/settingsdontthroughthelist)
- [「StarVoyager」 by hosizoraru](https://github.com/hosizoraru/StarVoyager)
- [「SuperLyric」 by HChenX](https://github.com/HChenX/SuperLyric)
- [「SuperLyricApi」 by HChenX](https://github.com/HChenX/SuperLyricApi)
- [「WINI」 by ouhoukyo](https://github.com/ouhoukyo/WINI)
- [「WOMMO」 by YifePlayte](https://github.com/YifePlayte/WOMMO)
- [「Woobox For MIUI」 by hosizoraru](https://github.com/hosizoraru/WooBoxForMIUI)
- [「Woobox For MIUI」 by Simplicity-Team](https://github.com/Simplicity-Team/WooBoxForMIUI)
- [「XiaomiHelper」 by HowieHChen](https://github.com/HowieHChen/XiaomiHelper)
- [「Xposed」 by rovo89, Tungstwenty](https://github.com/rovo89/XposedBridge)
- [「XposedBridge」 by rovo89](https://github.com/rovo89/XposedBridge)
- [「ZygiskNext」 by LSPosed](https://github.com/LSPosed/ZygiskNext)
- [「.xlDownload」 by Kr328](https://github.com/Kr328/.xlDownload)
