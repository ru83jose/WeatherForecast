# Weather Forecast Android

一個基於 Clean Architecture 和 Jetpack Compose 的現代化天氣預報 Android 應用程式，提供多城市天氣監控和直觀的使用者體驗。

## 功能特色

- 🌤️ **今日天氣**：即時溫度、體感溫度、天氣描述和詳細資訊（濕度、風速、氣壓、紫外線）
- 📅 **一週預報**：7 天天氣預報，包含最高/最低溫和降雨機率
- 🏙️ **多城市管理**：搜尋、新增、刪除城市，設定預設城市，支援城市天氣卡片顯示
- 🌡️ **單位切換**：支援攝氏度(°C)和華氏度(°F)即時切換
- ⏰ **時間軸預報**：今日 24 小時天氣時間軸（3 小時間隔）
- 🔄 **智慧快取**：5 分鐘 TTL 的記憶體快取機制，避免重複 API 呼叫
- 📱 **Material 3 UI**：使用 Jetpack Compose 和 Material 3 設計系統
- 🌍 **地理編碼**：使用 OpenWeatherMap Geocoding API 搜尋城市

## 技術架構

### 架構模式
- **Clean Architecture**：分層架構，職責分離，依賴倒置
- **MVVM + MVI**：ViewModel + StateFlow 狀態管理，單向資料流
- **Dependency Injection**：Hilt DI 框架，模組化依賴管理
- **Repository Pattern**：資料存取抽象層，支援快取和網路

### 技術棧
- **語言**：Kotlin 1.9.22
- **UI 框架**：Jetpack Compose + Material 3
- **網路請求**：OkHttp 4.12.0 + kotlinx.serialization
- **資料儲存**：DataStore Preferences (設定和城市資料)
- **非同步處理**：Kotlin Coroutines + Flow
- **依賴注入**：Hilt 2.48
- **JSON 序列化**：kotlinx.serialization 1.6.2

### 模組結構
```
:app                       // 主應用程式模組
├── MainActivity           // 應用程式入口點
├── WeatherApp            // 主要 UI 組合
└── SettingsViewModel     // 全域設定管理

:core:model               // 核心資料模型
├── domain/               // 領域模型 (City, Weather, Resource)
├── dto/                  // 資料傳輸物件 (API 回應)
└── mapper/               // 資料轉換器

:core:common              // 共用工具
├── Result                // 結果封裝類別
└── Extensions            // 擴充函數

:core:network             // 網路層
├── WeatherApiService     // OpenWeatherMap API 服務
├── NetworkModule         // Hilt 網路模組
└── OkHttpExtensions      // OkHttp 協程擴充

:core:datastore           // 資料儲存
├── UserPreferences       // 使用者偏好設定
└── DataStoreModule       // Hilt 資料儲存模組

:domain                   // 領域層
├── repository/           // Repository 介面
└── usecase/              // UseCase 業務邏輯

:feature:forecast         // 天氣預報功能
├── ui/                   // TodayScreen, WeekScreen
└── viewmodel/            // TodayViewModel, WeekViewModel

:feature:cities           // 城市管理功能
├── ui/                   // CitiesScreen, 搜尋對話框
└── viewmodel/            // CitiesViewModel
```

## 設定說明

### 1. API Key 設定

在 `local.properties` 檔案中新增 OpenWeatherMap API Key：

```properties
OWM_API_KEY=your_api_key_here
```

### 2. 取得 API Key

1. 前往 [OpenWeatherMap](https://openweathermap.org/api)
2. 註冊帳號並申請免費 API Key
3. 將 API Key 加入 `local.properties`

### 3. 建置專案

```bash
./gradlew assembleDebug
```

### 4. 執行測試

```bash
./gradlew test
```

## 專案結構

### Core 模組
- **model**：領域模型、DTO、Mapper
- **common**：共用工具、Result 封裝、擴充函數
- **network**：OkHttp 客戶端、API 服務、攔截器
- **datastore**：DataStore 封裝、偏好設定管理

### Domain 模組
- **UseCases**：業務邏輯封裝
- **Repository 介面**：資料存取抽象

### Feature 模組
- **forecast**：今日天氣和一週預報
- **cities**：城市搜尋和管理

## 主要功能

### 今日天氣 (TodayScreen)
- **主要資訊**：當前溫度、體感溫度、天氣描述
- **詳細資訊卡片**：濕度、風速、氣壓、紫外線指數
- **時間軸預報**：24 小時天氣時間軸（3 小時間隔）
- **即時更新**：支援手動刷新和自動快取更新

### 一週預報 (WeekScreen)
- **7 天預報**：每日最高/最低溫度
- **降雨機率**：每日降雨機率顯示
- **天氣描述**：每日天氣狀況和圖示
- **卡片式設計**：清晰的日期和天氣資訊展示

### 多城市管理 (CitiesScreen)
- **城市搜尋**：使用 Geocoding API 搜尋全球城市
- **城市卡片**：每個城市顯示當前溫度和天氣狀況
- **管理功能**：新增、刪除、設定預設城市
- **單位切換**：即時切換攝氏度/華氏度
- **搜尋對話框**：彈出式城市搜尋介面

### 智慧設定
- **溫度單位**：攝氏度(°C) / 華氏度(°F) 切換
- **時間週期**：今日 / 本週 檢視切換
- **快取管理**：5 分鐘 TTL 自動快取機制
- **錯誤處理**：網路錯誤重試和離線狀態處理

## API 整合

### OpenWeatherMap API
- **5 Day Weather Forecast API**：取得 5 天天氣預報資料
- **Geocoding API**：城市名稱轉換為座標
- **支援功能**：
  - 多語言支援（繁體中文）
  - 單位切換（公制/英制）
  - 詳細天氣資訊（濕度、風速、氣壓等）

### API 端點
```
GET /data/2.5/forecast
- 參數：lat, lon, units, lang, appid
- 回應：5 天天氣預報（3 小時間隔）

GET /geo/1.0/direct
- 參數：q (城市名稱), limit, appid
- 回應：城市座標和基本資訊
```

## 資料流程

### 主要資料流
1. **UI 觸發**：使用者操作觸發 ViewModel 方法
2. **UseCase 處理**：業務邏輯處理和資料驗證
3. **Repository 層**：檢查快取 → API 請求 → 資料轉換
4. **快取機制**：記憶體快取（5 分鐘 TTL）+ DataStore 持久化
5. **狀態更新**：StateFlow 更新 UI 狀態

### 快取策略
- **記憶體快取**：ConcurrentHashMap 儲存天氣資料
- **TTL 機制**：5 分鐘快取過期時間
- **持久化儲存**：DataStore 儲存使用者設定和城市列表
- **智慧更新**：快取有效時直接返回，無效時重新請求

## 錯誤處理

- **網路錯誤**：顯示錯誤訊息和重試按鈕
- **API 限流**：429 錯誤處理
- **無效 API Key**：401 錯誤
- **離線狀態**：無快取時顯示錯誤

## 效能優化

### 快取機制
- **智慧快取**：ConcurrentHashMap 記憶體快取，避免重複 API 呼叫
- **TTL 控制**：5 分鐘快取過期時間，平衡效能和資料新鮮度
- **快取策略**：檢查快取有效性，無效時自動重新請求
- **持久化儲存**：DataStore 儲存使用者設定和城市資料

### UI 最佳化
- **StateFlow 狀態管理**：單向資料流，避免不必要的重組
- **Compose 最佳化**：使用 `remember` 和 `LaunchedEffect` 最佳化重組
- **懶載入**：LazyColumn/LazyRow 處理大量資料
- **錯誤邊界**：優雅的錯誤處理和重試機制

### 網路最佳化
- **連線池**：OkHttp 連線池重用
- **請求合併**：避免同時發送重複請求
- **超時控制**：合理的網路超時設定（10s 連線，20s 讀取）

## 測試策略

### 單元測試
- **UseCase 測試**：業務邏輯測試，使用 MockK 模擬依賴
- **Repository 測試**：資料存取層測試
- **Mapper 測試**：DTO 轉換邏輯測試
- **ViewModel 測試**：狀態管理和 UI 邏輯測試

### 整合測試
- **MockWebServer 測試**：網路層整合測試
- **DataStore 測試**：資料儲存功能測試
- **API 服務測試**：OpenWeatherMap API 整合測試

### UI 測試
- **Compose UI 測試**：使用 Compose Test 框架
- **導覽測試**：螢幕間導覽流程測試
- **互動測試**：使用者操作和回應測試

### 測試工具
- **JUnit 4**：單元測試框架
- **MockK**：Kotlin Mock 框架
- **MockWebServer**：HTTP 伺服器模擬
- **Espresso**：UI 自動化測試

## CI/CD

使用 GitHub Actions 進行：
- 程式碼檢查 (lint)
- 單元測試
- 建置 APK
- 上傳測試報告

## 開發環境

### 系統需求
- **Android Studio**：Hedgehog | 2023.1.1 或更新版本
- **JDK**：17
- **Gradle**：8.2.0
- **最低 SDK**：API 26 (Android 8.0)
- **目標 SDK**：API 34 (Android 14)

### 核心依賴版本
- **Kotlin**：1.9.22
- **Compose BOM**：2023.05.01
- **Compose Compiler**：1.5.8
- **Hilt**：2.48
- **OkHttp**：4.12.0
- **kotlinx.serialization**：1.6.2
- **kotlinx.coroutines**：1.7.3
- **DataStore**：1.0.0
- **Navigation Compose**：2.7.6

## 授權

此專案僅供學習和面試使用。

## 應用程式截圖

### 主要功能展示
> 截圖將在實際執行後補充，包含以下畫面：
> - 今日天氣主畫面
> - 一週預報畫面
> - 城市管理畫面
> - 城市搜尋對話框
> - 設定選單

### UI 特色
- **Material 3 設計**：現代化的 Material Design 3 介面
- **深色主題**：預設深色主題，提供良好的夜間使用體驗
- **響應式設計**：適配不同螢幕尺寸和方向
- **直觀操作**：簡潔的導覽和清晰的資訊層次

## 已知限制

### 技術限制
- **無本地資料庫**：離線能力有限，需網路連線獲取天氣資料
- **記憶體快取**：應用程式重啟後快取會遺失，需重新請求
- **API 依賴**：完全依賴 OpenWeatherMap API，API 限制影響功能
- **最小 SDK**：僅支援 Android 8.0 (API 26) 以上版本

### 功能限制
- **無位置服務**：不支援 GPS 自動定位
- **無推播通知**：無天氣變化通知功能
- **無歷史資料**：不儲存歷史天氣記錄
- **有限離線**：無離線模式支援

## 未來改進

### 短期目標
- [ ] 加入 Room 本地資料庫
- [ ] 實現位置權限和自動定位
- [ ] 加入天氣變化推播通知
- [ ] 優化錯誤處理和使用者體驗

### 長期目標
- [ ] 多語系支援 (i18n)
- [ ] 地圖整合和視覺化天氣
- [ ] 離線模式支援
- [ ] 小工具 (Widget) 支援
- [ ] 天氣圖表和分析功能
- [ ] 社交分享功能

