# 移动开发技术及应用

> [!NOTE]
> - `Android/` 为课程实践项目「校园通讯录」，预置账号密码以明文存放在本地仅作课堂演示。

## 目录结构

| 目录 / 文件 | 说明 |
| --- | --- |
| [`Android/`](Android/) | 「校园通讯录」Android Java 工程 |
| [`HarmonyOS/`](HarmonyOS/) | 鸿蒙工程占位目录（目前仅含 `.gitkeep`） |
| [`AGENTS.md`](AGENTS.md) | 仓库协作与 Git 提交约定 |

## 功能概览（Android）

应用包名为 `com.example.campusdirectory`，已实现以下模块：

- **登录与欢迎页**：登录校验、记住密码、自动登录与退出登录（`MainActivity`、`UserActivity`、`LoginPrefs`）
- **通讯录**：按分组浏览、新增、编辑与复制号码（`ContactsActivity`、`ContactEditActivity`、`ContactStore`）
- **文件管理**：内部与外部存储文件浏览及基本操作（`FileManagerActivity`、`FileStorageHelper`）
- **备忘录**：基于内部存储的备忘录增删改查（`MemoActivity`、`MemoEditActivity`、`MemoStore`）
- **用户管理**：基于 `SQLiteOpenHelper` 的用户表维护与登录鉴权（`UserManageActivity`、`UserEditActivity`、`UserStore`）

首次初始化数据库时会预置三个演示账号（密码均为 `123456`）：

| 用户名 | 角色 |
| --- | --- |
| `demo` | 学生 |
| `teacher` | 教师 |
| `admin` | 管理员 |

## 环境与运行

- **Java**：17
- **Android Gradle Plugin**：9.5.2（Gradle 9.6.0）
- **SDK**：`compileSdk` / `targetSdk` 37，`minSdk` 24

使用 Android Studio 直接打开 `Android/` 目录运行即可；命令行构建调试包：

```bash
cd Android
./gradlew assembleDebug
```
