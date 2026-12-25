# PaperDot

**A quiet, e-ink-first personal inbox for Android and Windows.** A prototype designed for BOOX-style Android tablets, with a simple monochrome interface, typed or dictated notes, local audio recording, and optional Markdown delivery to an Obsidian vault over a trusted private Wi-Fi network.

## Features
- Todo and thought capture, office inbox, reflection prompts (White Note), diary and history.
- Offline local storage; distinct category-level opt-in synchronization to the paired receiver.
- Authenticated AES-GCM packets and nonce-bound acknowledgements; retry queue and conflict status.
- Optional task email drafts addressed to a user-configured Dot mailbox. You review and send in your own mail app; a draft is not proof of task creation.
- No OpenAI API keys, proprietary service client, automatic email dispatch or embedded account configuration.

## Running the receiver
1. Install Python 3.10+ with Tk and create a virtual environment: `python -m venv .venv`.
2. Activate it on Windows: `.venv\Scripts\Activate.ps1`; install `pip install -r requirements.txt`.
3. Run `python receiver.py` or double-click Start-PaperDot.cmd. Choose your own existing Obsidian vault (must contain .obsidian), then its trusted private IPv4 address. The receiver creates its own random pairing key.
4. On Android, open pairing, enter that IP/key and choose which **new** text entries may sync. For office category use receiver 0.5. Do not forward the port or run this service on public or shared networks. If your firewall requires a rule, limit it to private networks/trusted peers.
5. Notes are saved into the fixed subfolders listed in receiver.py; no vault path is sent to the tablet. Existing files are not overwritten.

## Build the prototype
Source only. Install a JDK, Python, Android SDK Platform 36 and Build Tools 36.0.0; configure ANDROID_HOME (and JAVA_HOME if needed). For another installed Android SDK platform, set PAPERDOT_ANDROID_PLATFORM to its directory name (e.g. android-37.0). Run `powershell -File build.ps1` on Windows, then `python check_apk.py`. The development signing key is created outside the repository. This public build uses a distinct development key; **it cannot update an APK signed with a different key**. Never uninstall an existing app to force an upgrade without first safeguarding local notes. Public debug build verified on Windows with SDK android-37.0 and Build Tools 36.0.0; device smoke testing remains outstanding.

## Tests
`python -m unittest -v test` uses isolated synthetic temporary files; Java interoperability tests require java and javac. Also compile and run the two pure JVM tests:
```
mkdir test-classes
javac -encoding UTF-8 -d test-classes android/DotMail.java android/HubStatus.java compile/DotMailTest.java compile/HubStatusTest.java
java -cp test-classes net.paperdot.DotMailTest
java -cp test-classes net.paperdot.HubStatusTest
```
No real mail, notes or external accounts are required.

## Status
Early prototype, Chinese UI, Android 8.0+ (target API 29); Android vendor speech recognition and email client availability vary. No ONYX SDK, external ASR/OCR or GPT integration is implemented. BOOX, Obsidian and Dot are independent third-party services/products; no affiliation or endorsement implied. See SECURITY.md for limitations and RELEASE_CHECKLIST.md before any public release.

## Demo and development status
- [Synthetic receiver demo](docs/DEMO.md) and [generated task](docs/synthetic-task.md)
- [Local verification](docs/VERIFICATION.md) and [test transcript](docs/test-transcript.txt)
- [Roadmap](ROADMAP.md) · [Changelog](CHANGELOG.md) · [Issue backlog](ISSUES.md)

## 中文简介
PaperDot 是面向墨水屏安卓设备的轻量记录中台：待办、办公收件、White Note、语音日记。文本可按类别选择同步到自己电脑的 Obsidian；音频仅本机。邮件模块只预填用户自己配置的接收地址，不代发邮件。请仅在可信私有网络测试。本仓库只提供源代码，不含签名 APK、个人路径或账号。
