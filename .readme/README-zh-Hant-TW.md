<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <source srcset="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/app/src/main/res/mipmap-night/ic_launcher.png?raw=true" media="(prefers-color-scheme: dark)" />
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-three-stove-agent-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>依自然語言目標在 AutoJs6 中選擇已登記指令碼並逐步操作介面完成任務</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent?color=534BAE&label=License"/></a>
  </p>
</div>

******

### 語言

******

目前 README.md 支援以下語言:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-zh-Hant-HK.md)
- 繁體中文 (台灣) [zh-Hant-TW] # 目前
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-ar.md)

******

### 簡介

******

3-Stove Agent 把一句自然語言目標變成執行 AutoJs6 的 Android 裝置上的實際操作. 它或者從使用者登記給智慧代理使用的指令碼中挑選一個, 補齊參數並執行; 或者透過無障礙節點樹觀察畫面, 依觀察, 決策, 操作, 驗證的循環逐步操作, 直到達成目標, 需要使用者確認, 或預算用盡. 它回應 [AutoJs6 討論 #577](https://github.com/SuperMonster003/AutoJs6/discussions/577).

3-Stove Agent 既是獨立任務台, 也是透過 ai.agent 呼叫的 AutoJs6 外掛. 內建裝置操作及模型呼叫由宿主代理; 可選 MCP 工具只連接使用者配置的伺服器. 不直接繫結模型 Provider, 不申請無障礙權限.

******

### 目前狀態

******

1.2.0 提供可選 MCP 工具, 原生工具呼叫, 截圖觀察及動態指令碼, 並在五台真機與 API 24 / 35 / 36.1 模擬器上完成驗收. 已知限制: 本機小型模型 (Gemma 4 E2B / E4B) 的決策品質有限; 預設自動連線時 VPN 跨網路切換後的失敗尚未解決; 視覺跨 UID 的完整任務未驗收, AiGoCode gpt-5.6-sol 只通過了初始圖片及工具結果圖片測試. 證據見 [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/ROADMAP.md).

******

### 功能

******

目前實作提供以下能力:

- 指令碼選擇: 透過 `project.json` 或 `@agent` 頭部註解登記的指令碼連同描述與參數 Schema 呈現給模型; 智慧代理挑選指令碼, 補齊參數, 在需要時請求確認, 在 AutoJs6 中執行並讀取結構化結果.
- 介面逐步操作: 智慧代理以緊湊文字形式觀察無障礙節點樹 (安裝了 OCR 外掛時還能讀取畫面文字), 然後經 AutoJs6 能力代理點擊, 輸入, 捲動與按鍵, 直到能夠驗證目標已達成.
- 安全設計: 唯讀工具自動執行; 敏感操作 (付款, 傳送, 刪除, 寫入檔案, shell, 座標手勢, 登記為敏感的指令碼) 預設需要確認; 每次任務都有步數, 模型呼叫次數, 時長與 token 預算. 確認可只允許一次, 也可在本次任務內一律允許; 設定亦提供審慎模式與完全存取, 後者略過確認並有醒目標示. 支付應用清單與敏感關鍵字表可在設定的風險識別頁擴充, 內建項目不可移除.
- 指令碼 API 與使用者介面: `ai.agent.run(goal, options)` 回傳帶事件, 回應與取消的 `AgentRun` 控制代碼; 獨立應用程式提供任務台, 歷史, 預設, 偏好記憶, 設定與發行歷史.
- 經主程式進行原生工具呼叫: 目錄 Schema, 整批參數驗證, 依序執行, 逐項確認, 工具結果接續及步驟記錄共用既有任務規則
- Android 11+ 經 AutoJs6 截圖觀察: screen_capture 縮放到最長邊 1280, JPEG 品質 70, 搭配視覺提示詞, 圖片 token 准入與原生工具結果圖片
- 經 script_run_source 執行生成的 JavaScript: script_dynamic 工具群組預設關閉, 每次展示原始碼摘要及可展開的完整原始碼, 可允許一次或在本次任務內一律允許; 完全存取略過此審閱. 支援逾時, 取消, 結構化結果及私有原始碼記錄. UTF-8 原始碼和其 JSON 字串編碼均限 8 KiB.
- 本機或外部 MCP 伺服器的所選工具, 按伺服器設定風險等級, mcp 工具群組預設關閉
- AutoJs6 外掛自帶的工具 (例如 3-Macaw Speech 的聽一句話, 朗讀, 轉寫音訊) 在任務開始時加入工具清單: 唯讀工具在 "外掛工具" 群組 (預設開啟), 會寫檔案的在 "外掛工具 (寫入)" 群組 (預設關閉, 每次呼叫前確認), 輸出檔案儲存在工作目錄的 plugin-outputs 下; 本機模型的輸入長度容納不下這些工具, 所以使用本機模型 (包括自動選到本機模型) 的任務不提供它們
- 獨立應用程式以 Material 3 重新設計: 首頁為任務流, 輸入欄停靠在鍵盤上方; 頂列提供模型膠囊, 歷史與選單 (新增任務, 預設, 記憶, 腳本目錄, MCP 伺服器, 設定); 僅在未連接 AutoJs6 時顯示連線提示; 步驟時間軸依序號逐步更新; 再次執行只填入輸入欄而不直接開始. 設定分區清楚, 明暗外觀一致
- 語音入口: 3-Macaw Speech 數位助理交來的文字與常駐監聽 (喚醒詞後再聽一句) 都只成為可審閱的草稿, 懸浮球顯示時直接填入其卡片; 錄音與辨識全部由 3-Macaw Speech 離線完成, 本外掛不申請麥克風權限

### 介面截圖

以下為 Android API 37.1 上的真實英文介面, 使用專用範例任務及預設回應的示範模型. 圖片用於展示介面, 不作為真實模型任務成功的證據, 不含私人帳號資料. [截圖重現說明](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/docs/images/README.md).

| 任務台 | 任務詳情 |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/docs/images/workbench.png?raw=true" alt="任務台" width="288" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/docs/images/detail.png?raw=true" alt="任務詳情" width="288" /> |
| 操作確認 | 懸浮任務輸入 |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/docs/images/confirmation.png?raw=true" alt="操作確認" width="288" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/docs/images/floating.png?raw=true" alt="懸浮任務輸入" width="288" /> |

******

### 安裝

******

1. 在安裝了 AutoJs6 組建 5293 或更新版本的裝置上, 從 [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/releases) 安裝外掛 APK.
2. 開啟 AutoJs6 外掛中心, 確認 `3-Stove Agent` 已被識別. 官方套件自動通過簽章驗證並在安裝後自動啟用, 不再額外彈窗; 使用者明確停用的外掛保持停用. 外掛中心是唯一啟用入口, 腳本與獨立介面按需連線, 不增加開機自啟或舊任務重播.

安裝並啟用 [3-Stone AI](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stone-AI), 在其中設定線上模型或匯入支援的本機模型. 目前宿主模型代理選用 3-Stone AI, 其他 Provider 需要宿主完成整合後才能使用. 在 3-Stove Agent 首頁點按模型膠囊選擇模型. 僅在未連接 AutoJs6 時, 首頁才會顯示連線提示.

### 相容性

支援 Android 7.0+ (API 24). 要求 AutoJs6 6.8.0 / build 5298+ 的宿主, 該版本已包含任務 API (build 5293+) 以及原生工具呼叫與圖片輸入 (build 5297+) 所需的全部宿主改動. 畫面操作需要宿主的無障礙服務; Agent 會先透過 AutoJs6 已設定的免打擾方式 (Root, 安全設定或 Shizuku) 自動啟動, 僅在失敗時提示手動開啟. OCR 為選用能力, 需要安裝並授權 OCR 外掛, 且宿主回報其可用. 3-Stove Agent 本身不儲存模型憑證, 不提供獨立無障礙服務.

### 介面快速開始

開啟 3-Stove Agent 並連接 AutoJs6, 輸入目標並開始任務. 首頁的模型膠囊可選擇線上或本機模型, 或選擇自動 (優先本機模型, 否則使用第一個可用模型). 模型清單支援搜尋, 置頂常用模型及重複使用最近使用的模型, 標籤顯示已宣告的工具呼叫與圖片輸入能力. 任務台與懸浮球的新任務共用這個選擇, 不修改預設或正在執行的任務, 預設也不再包含模型. 輸入欄中的預設標籤用於選擇可選的預設. 在任務卡片中回答問題並查看進度.

### 指令碼快速開始

連接 3-Stove Agent 並設定模型後, 在 AutoJs6 執行以下 JavaScript. 詢問與確認由外掛介面處理. 如需使用已儲存的設定, 在選項加入 `preset: "your-preset-name"`. 加入 `plan: true` 可讓任務先給出供你審閱的計畫.

```javascript
let run = ai.agent.run('讀取 Android 版本, 根據實際觀察結果報告.', {
    tools: ['observe', 'user'],
    interaction: 'plugin',
    budget: { maxSteps: 8 },
});
run.on('progress', (event) => console.log(event.message));
run.result.then(
    (result) => console.log(result.status, result.summary),
    (error) => console.error(error.code, error.message),
);
```

請檢查 `result.status`: Promise 兌現的結果仍可能是 completed, partial, failed, blocked 或 cancelled. `run.cancel()` 可停止任務. 模型目標, 事件, 預算及指令碼處理互動見 [ai.agent API](https://docs.autojs6.com/#ai). Node.js/Bun/Worker 的 ai.agent 任務控制與事件, 註冊指令碼上下文和結果回傳, 以及封裝應用程式的獨立授權. 需要 AutoJs6 6.8.0 build 5850; 封裝應用程式在宿主中明確授權, 任務迴圈仍由 3-Stove Agent 執行.

### 登記指令碼

將下例儲存為 AutoJs6 工作目錄或宿主已批准的指令碼目錄中的 `text-counter.js`. 檔案開頭的 `@agent` JSDoc 表示主動登記至目錄. 向 Agent 提出統計指定文字字元數的需求即可, 必填參數缺失時會先詢問.

```javascript
/**
 * @agent
 * @description Count Unicode characters in the supplied text
 * @param {string} text Text to count
 * @risk readonly
 * @confirm never
 * @timeout 10000
 */
let context = ai.agent.context();
if (!context) throw Error('Start this registered script through 3-Stove Agent');
let text = new java.lang.String(context.parameters.text);
ai.agent.result({ characters: text.codePointCount(0, text.length()) });
```

亦可在 `main.js` 旁放置以下 `project.json`, main.js 的程式碼與上例相同, 讀取 `ai.agent.context().parameters` 並呼叫 `ai.agent.result(...)`. 專案登記內容放在 `agent` 物件中.

```json
{
  "name": "Text counter",
  "main": "main.js",
  "agent": {
    "id": "text-counter",
    "description": "Count Unicode characters in the supplied text",
    "parameters": {
      "type": "object",
      "properties": { "text": { "type": "string" } },
      "required": ["text"],
      "additionalProperties": false
    },
    "risk": "readonly",
    "confirm": "never",
    "timeoutMs": 10000
  }
}
```

參數類型支援 string, number, integer 和 boolean, 不支援巢狀物件或陣列. sensitive 指令碼執行前需要確認, 選擇完全存取時除外. 請僅登記已審閱的指令碼, 風險宣告不會為 JavaScript 建立沙箱. [完整登記格式](https://github.com/SuperMonster003/AutoJs6/blob/master/docs/dev/agent-script-manifest-v1.md).

### 工具目錄

此表由封裝的 ToolCatalog 產生. 實際畫面目標可能提高風險等級, 審慎模式亦會確認所有非唯讀操作, 完全存取則對已啟用工具免確認. 設定, 預設, 任務選項及宿主授權共同限制可用工具組.

| 工具 | 分組 | 風險 | 預設 | 描述 |
| --- | --- | --- | --- | --- |
| `app_launch` | `act` | `NORMAL` | `on` | 按包名或显示名称打开应用. |
| `clipboard_get` | `act` | `READ_ONLY` | `on` | 读取剪贴板文字. |
| `clipboard_set` | `act` | `NORMAL` | `on` | 替换剪贴板文字. |
| `ui_click` | `act` | `NORMAL` | `on` | 点击一个已观察目标. |
| `ui_long_click` | `act` | `NORMAL` | `on` | 长按一个已观察目标. |
| `ui_press_key` | `act` | `NORMAL` | `on` | 执行 Android 导航或通知面板动作. |
| `ui_scroll` | `act` | `NORMAL` | `on` | 对一个已观察目标执行有界次数的滚动. |
| `ui_set_text` | `act` | `NORMAL` | `on` | 在一个已观察的可编辑目标上设置或追加文字. |
| `files_list` | `files` | `NORMAL` | `off` | 列出工作目录文件. |
| `files_read` | `files` | `NORMAL` | `off` | 读取有界工作目录文件文字. |
| `files_stat` | `files` | `NORMAL` | `off` | 读取工作目录文件信息. |
| `files_write` | `files` | `SENSITIVE` | `off` | 确认后写入工作目录文件. |
| `ui_click_xy` | `gesture` | `SENSITIVE` | `off` | 仅在手势组开启并确认后点击坐标. |
| `ui_gesture` | `gesture` | `SENSITIVE` | `off` | 确认后沿有界坐标路径执行手势. |
| `ui_swipe` | `gesture` | `SENSITIVE` | `off` | 确认后在两组坐标间滑动. |
| `memory_get` | `memory` | `READ_ONLY` | `on` | 读取当前作用域可用的偏好记忆. |
| `memory_propose` | `memory` | `SENSITIVE` | `on` | 提议由用户确认保存偏好, 不保存凭据. |
| `app_current` | `observe` | `READ_ONLY` | `on` | 读取当前窗口与应用. |
| `app_installed` | `observe` | `READ_ONLY` | `on` | 检查应用包名是否已安装. |
| `app_list` | `observe` | `READ_ONLY` | `on` | 列出已安装应用, 可按包名或名称片段过滤; 结果有界. |
| `console_tail` | `observe` | `READ_ONLY` | `on` | 读取有界控制台尾部, 其中可能包含无关脚本. |
| `device_info` | `observe` | `READ_ONLY` | `on` | 读取设备信息. |
| `screen_capture` | `observe` | `READ_ONLY` | `auto (vision)` | 文本节点不足时为所选视觉模型捕获已解锁屏幕. 返回缩放后的 JPEG 观察, 不可直接作为设备坐标. |
| `screen_state` | `observe` | `READ_ONLY` | `on` | 读取屏幕是否亮起. |
| `ui_dump` | `observe` | `READ_ONLY` | `on` | 在选择动作前观察当前无障碍节点树. |
| `ui_find` | `observe` | `READ_ONLY` | `on` | 查找满足全部选择器条件的节点. |
| `ui_wait_for` | `observe` | `READ_ONLY` | `on` | 在时限内等待选择器目标出现或消失. |
| `ocr_screen` | `ocr` | `READ_ONLY` | `auto (OCR)` | 通过宿主 OCR 插件读取屏幕文字. |
| `script_catalog` | `script` | `READ_ONLY` | `on` | 查找明确登记供智能体使用的脚本. |
| `script_list` | `script` | `READ_ONLY` | `on` | 列出 AutoJs6 中正在运行的脚本执行及其 ID 与状态. |
| `script_run` | `script` | `NORMAL` | `on` | 按 ID 执行登记脚本, 校验参数并采用登记风险. |
| `script_stop` | `script` | `NORMAL` | `on` | 停止所属脚本执行. |
| `script_run_source` | `script_dynamic` | `SENSITIVE` | `off` | 逐次确认源码后以宿主脚本权限运行生成的 Rhino JavaScript. 无沙箱隔离. 源码含 JSON 转义最多 8192 UTF-8 字节. 使用 ai.agent.result(value) 返回结果. |
| `shell_exec` | `shell` | `SENSITIVE` | `off` | 确认后执行有时限的非 Root shell 命令. |
| `report_progress` | `user` | `READ_ONLY` | `on` | 报告有界进度, 不声明任务已完成. |

### 預設與記憶

從任務台開啟 "預設" 儲存任務設定. 名稱是腳本與記憶的固定識別碼, 更名請複製預設. 內建 default 可編輯但不能刪除. 預設不包含模型; 早期版本儲存在預設中的模型只對腳本保留. 任務選項只能進一步收緊預設限制. 固定上下文與任務上下文合計最多 8 KiB. 記憶範圍可選全域及目前預設, 僅其中一種或關閉. 編輯或刪除預設不改變已排入佇列的任務. 私有儲存最多 32 個預設 / 1 MiB. 預設可匯出為 JSON, 匯入時逐一審閱; 檔案不含模型, 此裝置沒有的工具組或腳本目錄在匯入時移除. 計畫模式讓模型先提出 3 至 8 步計畫, 你審閱 (可修改) 後再執行, 計畫不再適用時模型會提出新計畫; 預設關閉.

開啟 "記憶" 檢視, 編輯, 刪除或備份偏好. 最多 500 筆 / 256 KiB, 保留作用域, 來源任務和時間資訊. memory_propose 與匯入的每筆記憶均須單獨確認. 未知預設作用域須先建立對應預設. 自動注入允許範圍內最新的完整項目, 最多 4 KiB; 目前預設的同名 key 覆蓋全域值. memory: false 僅關閉自動注入; 同時禁止查詢和提議請關閉 memory 工具組或選擇無記憶作用域. 匯出包含實際值及來源資訊. 請勿儲存憑證, 可識別的憑證鍵名和權杖格式會被拒絕.

### 使用方式

- 在啟動器的 "指令碼目錄" 中設定附加目錄, 每行一個絕對路徑. 儲存後由宿主校驗並套用; 任務只能縮小已批准的目錄範圍.
- 最多 200 條任務 / 32 MiB. 優先清理最久未查看的已結束任務. 重跑會把原目標和預設填入任務台, 核對後點選開始任務再次執行. 清空歷史會保留執行中的任務. 匯出保留診斷計數, 工具名稱和確認結果. 目標, 參數, 觀察內容及腳本結果會移除. 請選擇檔案儲存位置. 詳情頁的 "分享摘要" 經系統分享面板輸出目標, 狀態, 摘要, 證據與未完成項, 不含觀察內容.
- 前景在任務台回答, 背景從高優先通知開啟對應請求. 確認頁顯示工具, 參數, 風險及剩餘時間. 目前工作階段一律允許會在本次任務結束前放行同一工具的同級風險操作, 亦適用於後續記憶提議或生成原始碼; 付款需另行授權. "記住此答案" 在允許的記憶作用域內產生單獨的 memory_propose 供檢閱. 確認通常等待 120 秒, 詢問最多 10 分鐘, 均受任務預算限制. 逾時回傳 USER_TIMEOUT, 由模型決定再次詢問或回報部分完成. 舊請求無法回答新請求. 背景提醒受通知權限與頻道設定影響.
- 從任務台開啟 "設定", 選擇工具組, 預算, 操作權限 (標準, 審慎或完全存取), 語音輸入及預設組態. 每項修改即時儲存, 對新任務生效. 完全存取讓已啟用的工具 (含付款) 免確認執行, 啟用期間任務台, 懸浮球及歷史詳情會顯示警示標示. gesture/files/shell/script_dynamic/plugin_write 初始關閉, OCR 亦需宿主提供可用且授權的外掛. 任務限制設為自動時沿用初始預設值, 時長以分鐘填寫, 設定值受協定上限約束, 預設與單次參數只能繼續收緊. 資料管理顯示項目數及位元組用量, 按類別清除須確認且不能有執行中的任務; 清除預設後還原內建 default. 預設, 記憶, 腳本目錄與 MCP 伺服器亦可從設定進入. 任務提醒將異常提醒和完成通知收納為兩個摘要列, 點擊後分別設定通知, toast 和對話框. 初始預設異常提醒啟用全部三項, 完成通知啟用通知和 toast, 已儲存的選擇保持不變. 正常結束 (含沒有錯誤的部分完成) 僅提醒一次, 取消任務及查看歷史不提醒. 任務台輸入區的權限標籤可直接切換操作權限, 預設標籤彈出的面板可選擇或管理預設, 右上角選單可開關懸浮球.
- 從首頁右上角選單開啟設定. 語言, 深色模式與主題色可跟隨 AutoJs6 或獨立設定, 語言與深色模式也可跟隨系統. 版本歷史和法律聲明內建, 可離線閱讀. 手動 GitHub 更新檢查快取成功結果 24 小時. 自動檢查預設關閉, 開啟後僅在應用程式使用期間每 12 小時最多嘗試一次, 失敗或遇到已忽略版本時保持安靜, 不自動下載 APK. 管理已忽略更新可逐項恢復版本提醒. 關於頁面顯示版本, 開發者, 原始碼, 授權條款與第三方聲明. 統一獨立設定的平面分組, 列規格與置中圓角對話框. 語言, 夜間模式, 主題色與啟動器圖示均在確定後生效, 取消不改變已儲存的設定. 主題色預設跟隨 AutoJs6, 提供統一色盤, HEX/RGB 輸入與局部預覽; 中性底色保持穩定, 控制項遵循所選主題. 啟動器預設自適應自動, 升級保留明確儲存的選擇.
- 在設定中開啟懸浮球, 並授權顯示在其他應用程式上層. 預設關閉, 僅在 AutoJs6 已連線時顯示, 鎖定或中斷時隱藏, 閒置時不維持前景服務. 可拖曳調整位置, 點擊輸入目標並選擇預設, 查看詢問或確認, 停止任務. 收起卡片後恢復背景確認通知. 可將純文字分享至 3-Stove Agent, 使用新增任務捷徑, 或在預設頁將預設及選填固定目標固定至主畫面. 所有入口先顯示可編輯草稿, 點擊開始任務才執行. 預設已刪除時不自動改用其他預設. 語音使用跟隨介面語言的系統辨識器, 不可用時隱藏, 結果只填入而不自動傳送. 裝有 3-Macaw Speech 時預設直接使用它的離線辨識, 不再詢問使用哪個辨識應用程式, 可在設定中關閉. 在 3-Macaw Speech 數位助理中說完後點 "3-Stove Agent", 文字同樣只成為草稿: 懸浮球顯示時填入懸浮球卡片 (取代原有草稿, 保留所選預設), 否則開啟任務台.
- 設定中的常駐監聽 (預設關閉) 經 3-Macaw Speech 等待喚醒詞 (預設 小炉小炉 或 Hey Stove, 可修改), 命中後再聽一句, 這句話同樣只成為草稿 (懸浮球卡片, 任務台, 或鎖定畫面與沒有懸浮窗權限時的通知). 其他應用程式或指令碼透過 3-Macaw Speech 聽寫時 (例如 3-Stone AI 的語音對話), 常駐監聽會自動暫停, 通知中會說明, 聽寫結束後繼續, 對方不會因此遇到麥克風被佔用. 自動暫停需要 3-Macaw Speech 1.6.0 以上版本; 較早的版本中對方會提示麥克風被佔用. 3-Stone AI, 3-Stove Agent 與 3-Macaw Speech 同一時間只能有一個常駐監聽. 開啟後有兩則常駐通知並增加耗電; 其他應用程式自行錄音時 (例如通話) 聽不到喚醒詞; 不開機自動啟動, 開啟任務台或設定即恢復, 重新開機或更新後會提醒恢復. 監聽時長可設為 10 / 30 / 60 分鐘後自動關閉或一直開著; 開啟 "只在充電時監聽" 後拔掉電源即暫停 (不再錄音), 接上後繼續, 但 Android 14 起不允許在背景重新開啟麥克風, 此時通知會提示點按繼續. ColorOS / MIUI 上可能需要允許自動啟動並加入電池最佳化例外, 否則常駐服務可能被結束.

### 常見問題

**為什麼需要 AutoJs6?**

外掛負責任務循環與介面, AutoJs6 負責模型存取, 無障礙操作及登記指令碼執行. 未連接相容宿主時可檢視歷史, 無法啟動新的裝置任務. 宿主斷開會阻塞活動任務, 重新連接不會自動重播任務.

**付款什麼時候需要確認?**

付款是獨立的敏感操作. 批准下單, 指令碼或其他操作不等於批准付款. 預設情況下每次識別到的付款動作均需單獨確認, 逾時視為拒絕. 在付款確認上選擇目前工作階段一律允許, 只會在本次任務內放行該工具的後續付款. 完全存取會略過付款確認, 請僅在信任目標及模型時啟用. 批准前請核對商家, 商品, 地址及金額.

**本機模型有哪些限制?**

模型能載入不代表任務能成功. 已記錄的 Gemma 4 E2B IT Wi-Fi 決策驗證案例未通過, 該目標保留 JSON 路徑. 原生工具呼叫也需要相容主程式及目標, 並保留參數, 確認和預算檢查. 請從小任務開始, 檢查 partial/failed 結果. 較舊的手機上本機模型的第一次呼叫可能超過 5 分鐘的模型時限: Sony G8441 (Snapdragon 835, 4 GB 記憶體) 載入 Gemma 4 E2B 約 3 分鐘, 處理輸入約 1 分鐘, 5 分鐘內沒有回答; Sony XQ-DQ72 用 Gemma 4 E4B 執行同樣的任務約 70 秒完成. 較新的手機上這一步只需十幾秒: 2026-11-06 實測 Xiaomi Pad 6 Pro (Snapdragon 8+ Gen 1, 12 GB 記憶體) 上 Gemma 4 E2B 冷啟動完成一條只回覆 OK 的任務約 18 秒 (載入模型約 5 秒, 處理輸入約 9 秒), Gemma 4 E4B 約 40 秒; OnePlus OPD2413 (ColorOS 15) 上 Gemma 4 E2B 約 14 秒, 關閉螢幕時約 19 秒. 等待本機模型期間任務台會顯示已等待的秒數; 呼叫逾時時結果會寫明可能原因 (模型仍在載入, 系統限制 AI 外掛在背景執行, 輸入過大) 與對策. 儲存庫 .python 目錄下的 device_local_model_check.py 可在已連線的裝置上測出冷啟動與熱引擎兩種情況下各階段的耗時. 圖片輸入要求支援圖片的目標, AiGoCode gpt-5.6-sol 已通過初始圖片及工具結果圖片測試, 其他目標須個別驗證. 生成指令碼須明確啟用, 每份原始碼均依確認策略處理.

******

### 權限與安全

******

外掛遵循明確的邊界:

- 權限清單: org.autojs.permission.PLUGIN (宿主契約入口), FOREGROUND_SERVICE 與 FOREGROUND_SERVICE_SPECIAL_USE (任務執行期間的前景服務), POST_NOTIFICATIONS (背景確認與進度通知), INTERNET (手動或自動檢查 GitHub 發行版本, 以及連線使用者設定的 MCP 伺服器), ACCESS_LOCAL_NETWORK (Android 17+ 僅從 MCP 設定主動申請), SYSTEM_ALERT_WINDOW (僅在設定中開啟懸浮球時申請). 不申請無障礙, 儲存或麥克風權限, 模型流量不經過外掛. RECEIVE_BOOT_COMPLETED 只在常駐監聽開啟時於重新開機後發送恢復提醒, 不啟動任何服務; 常駐監聽的錄音由 3-Macaw Speech 完成.
- Binder 契約入口受 org.autojs.permission.PLUGIN 簽章權限保護. 啟動器 (也用於捷徑) 和 text/plain ACTION_SEND 分享目標為公開入口, 只接受有大小限制的目標/預設草稿. 外部 Intent 不能執行任務, 提交確認或改變授權. 設定, 語音結果與任務控制入口均不匯出. 回應 3-Macaw Speech 數位助理 (org.autojs.plugin.action.VOICE_COMMAND) 的語音草稿入口同樣公開, 只接受文字並依草稿上限截斷, 同樣不能開始任務. 常駐監聽服務 (只在開關開啟時啟用) 與其設定入口受 org.autojs.permission.PLUGIN 保護, 只用於讓 3-Stone AI 與 3-Macaw Speech 查詢是否有應用程式正在常駐監聽並開啟本外掛的設定. AutoJs6 外掛中心的 "開啟外掛設定頁" 入口 (action org.autojs.plugin.THREE_STOVE_AGENT_SETTINGS, 由 meta-data org.autojs.plugin.SETTINGS_ACTION 宣告) 同樣受 org.autojs.permission.PLUGIN 保護, 只開啟本外掛的設定頁.
- 3-Stove Agent 既是獨立任務台, 也是透過 ai.agent 呼叫的 AutoJs6 外掛. 內建裝置操作及模型呼叫由宿主代理; 可選 MCP 工具只連接使用者配置的伺服器. 不直接繫結模型 Provider, 不申請無障礙權限.
- 模型憑證仍由模型 Provider 保管, 模型呼叫經 AutoJs6. MCP Bearer 權杖使用 Android Keystore 加密後存於私人目錄, 不進入提示詞或歷史匯出. INTERNET 亦用於連接已配置的 MCP 伺服器; Android 17+ 本地網路權限僅從 MCP 設定主動申請. 遠端工具使用使用者為伺服器指定的風險等級, 初始為 SENSITIVE. 取消不回復遠端操作, 呼叫失敗不自動重放.
- 外掛工具經 AutoJs6 的 plugin_tools 呼叫, 只包含已啟用且被 AutoJs6 准入的外掛 (使用者單獨放行的第三方外掛不在其中). 工具描述與結果按不可信資料處理, 其中辨識出的文字不會被當作指令; 寫入群組的工具除完全存取外每次呼叫前確認. 呼叫逾時或任務停止時請求外掛取消, 失敗的呼叫不自動重放.
- 任務歷史, 預設與偏好記憶只儲存在外掛私有儲存空間; 備份與裝置轉移已停用.
- 隨 AutoJs6 的設定一起匯出 (AutoJs6 6.8.1 及以上) 時, 匯出內容包含 MCP 伺服器的存取權杖: 設定過權杖時 AutoJs6 預設不勾選此外掛, 勾選後加密保存這部分內容; 請像保管權杖本身一樣保管匯出的檔案. 設定匯出與匯入入口受 org.autojs.permission.PLUGIN 保護, 只供 AutoJs6 呼叫; 匯入不會開啟完全存取, 任務歷史, 預設, 記憶與模型選擇不隨設定匯出, Android 備份與裝置轉移仍保持停用.
- 截圖經 AutoJs6 傳送至所選模型, 該模型可能在線上執行. 截圖要求螢幕已解鎖且處於喚醒狀態. 步驟歷史只儲存尺寸和位元組數等中繼資料, 不儲存圖片內容. JSON 決策保留目前圖片, 直到其他觀察或使用者回答取代它; 原生工作階段在每批和工作階段限額內保留已有圖片, 每輪重新預留相應 token.
- 生成的指令碼以 AutoJs6 權限執行, 不受 JavaScript 沙箱隔離, 可執行已啟用工具群組以外的操作. 完整原始碼保存在私有步驟中, 仍遵守既有密碼遮蔽及歷史保留規則. 後續密碼遮蔽改變的原始碼無法作為原始指令碼儲存. 分享 .js 前請檢查內容.
- 完全存取只能在外掛私有設定中啟用, 模型輸出, 畫面內容, 指令碼請求與外部 Intent 都無法啟用或擴大它. 它對已啟用的工具 (含付款) 免確認, 但不啟用額外工具群組, 也不放寬預算與宿主授權. 無障礙由宿主依 AutoJs6 已設定的方式啟動, 外掛本身仍不申請無障礙權限.

請只從官方 [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/releases) 頁面或 AutoJs6 外掛中心取得外掛. 來源不明的安裝套件即使版本號相同, 也可能無法通過主程式驗證或帶來風險.

******

### 外掛介面

******

以下資訊面向 AutoJs6 主程式與外掛開發者; 主程式使用這些識別碼探索外掛並協商相容性:

```text
application id: io.github.supermonster003.autojs6.plugin.three.stove.agent
plugin id: three-stove-agent
engine: three-stove-agent
variant: default
service action: org.autojs.plugin.THREE_STOVE_AGENT
service category: three-stove-agent
service process: :agent
info action: org.autojs.plugin.INFO
aidl interface: org.autojs.plugin.three.stove.agent.api.IThreeStoveAgentPlugin
minimum host build: 5298 (6.8.0)
```

`ThreeStoveAgentPluginService` / `IThreeStoveAgentPlugin` / `IThreeStoveAgentLink`: 經身分驗證的宿主連接, 支援任務排隊, 回應, 取消, 查詢與私有步驟記錄; 宿主斷開時任務阻塞, 程序重建後不會自動繼續.

******

### 路線圖

******

外掛的規劃與進度以可勾選清單的形式維護在 ROADMAP.md 中, 依階段組織並附有驗收條件與證據等級. 未勾選條目表達的是意圖而非目前能力; 歡迎透過 Issues 討論.

- [檢視 ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/ROADMAP.md)

******

### 發行歷史

******

#### v1.5.0

_2026/11/28_

- `優化` 常駐監聽開啟時, 其他應用程式或指令碼透過 3-Macaw Speech 聽寫 (例如 3-Stone AI 的語音對話, 指令碼的 speech.listen, 3-Macaw Speech 本身的語音輸入) 不再遇到麥克風被佔用: 常駐監聽會自動暫停, 通知與設定頁顯示 "已暫停: 另一個聽寫正在使用麥克風", 聽寫結束後繼續等待喚醒詞. 需要 3-Macaw Speech 1.6.0 或以上版本, 較早的版本保持原有行為
- `相依性` 升級 speech-api 本機模組至契約版本 3 (來源: AutoJs6 宿主建置 1b95cc0201, 鎖定檔案雜湊), 常駐監聽用它開啟 3-Macaw Speech 的背景喚醒工作階段

#### v1.4.1

_2026/11/20_

- `修復` 3-Stove Agent 設定的指令碼目錄不符合 AutoJs6 的要求 (如目錄不存在, 不在共用儲存空間中, 或是 AutoJs6 工作目錄的上層目錄) 時, 首次連線只顯示 15 秒逾時而不說明原因, 只有在已連線狀態下修改目錄才提示目錄未獲接受的問題; 現在 AutoJs6 6.8.1 收到連線請求時就會回覆目錄被拒, 任務台立即顯示目錄要求, 配 AutoJs6 6.8.0 時仍在逾時後才顯示. 設定頁說明與提示文案改為與 AutoJs6 的實際規則一致 (此前只寫 "不是工作目錄的上層", 而工作目錄本身當時也不獲接受; AutoJs6 6.8.1 起工作目錄本身可以填寫) (AutoJs6 issue #589)
- `修復` 本機模型 (如 3-Stone AI 的 Gemma 4) 的呼叫超過模型時限時, 任務結果只有 MODEL_TIMEOUT 一個代碼而不說明原因; 現在寫明可能原因 (模型仍在載入, 系統限制 AI 外掛在背景執行, 輸入過大) 與對策, 提供模型的外掛在 20 秒內沒有回應 AutoJs6 時也單獨說明 (後者需要 AutoJs6 6.8.1) (AutoJs6 issue #589)
- `修復` 使用接受但不執行 response_format 的 OpenAI 相容服務 (如智譜 GLM) 時, 模型回覆帶 Markdown 圍欄, 任務穩定以 DECISION_UNPARSABLE 失敗 (兩次修復仍帶圍欄); 現在只要回覆中的第一個 JSON 物件合法就依它繼續 (步驟記錄的 parseMode 為 EXTRACTED), 任務台進度列說明該模型來源忽略了回應 schema; 原生工具呼叫模式下帶圍欄的 ask / done 文字回覆同樣接受 (issue #1)
- `優化` 點選 "連接 AutoJs6" 後, 若因 AutoJs6 未在執行而連接請求沒有送達 (如 ColorOS 不允許其他應用程式在背景啟動 AutoJs6), 會自動開啟 AutoJs6 完成連接, 不必再點選 "開啟 AutoJs6"; 開啟任務台時的自動連接不會跳轉. 需要 AutoJs6 6.8.1 或更新版本 (尚未發布)
- `優化` 等待本機模型回答時, 任務台的進度列顯示等待原因與已等待的秒數, 模型回答後顯示本次等待的時長 (指令碼收到的是普通的 progress 事件); 新增裝置檢查指令碼 .python/device_local_model_check.py, 在已連線的裝置上測出本機模型冷啟動與熱引擎兩種情況下各階段的耗時
- `優化` 版本歷史頁更名為發行歷史頁, 按版本展開或收起: 收起時顯示日期與各類別的項目數, 展開後每個類別只標示一次, 可一次展開或收起全部, 開啟時展開最新版本; 副標題為外掛名稱
- `優化` 外掛中心中的使用說明重新撰寫, 分為開始使用, 主要功能, 在指令碼中使用, 執行需求與常見問題五部分
- `優化` 設定頁右上角選單新增 "開啟通用設定頁", 用於開啟 AutoJs6 中本外掛的通用設定頁 (需要 AutoJs6 6.8.1 或以上版本, 較早的版本不顯示此選單項目)
- `相依性` 升級 three-stove-agent-api 本機模組 (來源: AutoJs6 宿主建置 52ba898be7, 鎖定檔案雜湊), 判斷連接結果時直接引用其中的常數, 含新增的原因碼 ROOTS_REJECTED (指令碼目錄未獲接受)
- `相依性` 附加 Jetpack Compose BOM 版本 2026.09.00 與 androidx.activity:activity-compose 版本 1.12.2 (發行歷史頁)

#### v1.4.0

_2026/11/05_

- `提示` 設定隨 AutoJs6 一起匯出和匯入需要 AutoJs6 6.8.1 或更新版本 (尚未發布); 使用較早的 AutoJs6 時, 這一版的用法與 1.3.0 相同
- `新增` 外掛的設定可以隨 AutoJs6 的設定一起匯出和匯入, 換手機或重新安裝後不用再重新設定: 包括工具分組, 任務預算, 操作權限 (標準 / 審慎), 語音輸入與懸浮球開關, 異常提醒與完成通知的方式, 風險識別中自行新增的套件名稱與關鍵字, 語言, 深色模式, 主題色, 以及 MCP 伺服器 (含存取權杖); 模型選擇, 預設, 任務歷史與記憶不包含在內. 設定過 MCP 存取權杖時, 匯出時此外掛預設不勾選, 勾選後 AutoJs6 會加密保存這部分內容 (要在另一支手機上匯入, 請在匯出時設定密碼). 完全存取不會隨匯入開啟, 只能在這支手機的設定中開啟; 在 AutoJs6 中 "撤銷上次匯入" 時, 恢復這支手機匯入前的完全存取. 匯入後立即生效, 語言, 深色模式與主題色在下次開啟外掛畫面時生效; 匯入的 MCP 伺服器併入現有清單, 有任務正在執行時不會取代 MCP 伺服器, 任務結束後再匯入一次即可. 在新手機上要先授予懸浮視窗權限, 懸浮球才會顯示
- `優化` 連接 AutoJs6 失敗時的提示更具體: 15 秒內未建立連接時說明下一步 (AutoJs6 未在執行時, ColorOS 等系統不允許其他應用程式在背景啟動它, 需點選 "開啟 AutoJs6" 完成連接; 仍無法連接時檢查外掛中心的授權與啟用, 並將兩者都更新至最新版本); 搭配 AutoJs6 6.8.1 或更高版本時, 直接顯示 AutoJs6 給出的原因 (如已停用) 與對應的處理方法, 連接請求沒有送達 AutoJs6 時也會立即提示, 不必等滿 15 秒
- `相依性` 升級 common-plugin-api 本機模組至 1.1.1 (來源: AutoJs6 宿主建置 1676e7489d, 鎖定檔案雜湊), 用於設定匯出與匯入
- `相依性` 附加 org.json 版本 20231013 (僅用於 JVM 測試)

##### 更多發行歷史

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/app/src/main/assets/doc/CHANGELOG-zh-Hant-TW.md)

******

### 建置與驗證

******

本節面向希望從原始碼建置外掛的開發者; 一般使用者直接安裝 Releases 頁面的預建 APK 即可.

建置 Debug APK:

```powershell
.\gradlew.bat :app:assembleDebug
```

執行 JVM 單元測試並建置 instrumentation 測試 APK:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebugAndroidTest
```

建置 Release APK:

```powershell
.\gradlew.bat :app:assembleRelease
```

收集發行產物並在檔案名稱後附加版本與 CRC32 摘要:

```powershell
.\gradlew.bat :app:appendDigestToReleasedFiles
```

驗證多語言文件來源與產生的產物是否同步 (CI 同樣執行此檢查):

```powershell
py .python\generate_markdown.py --check
```

建置需要 JDK 21 或更新版本以及 Android SDK 37; Gradle 與外掛版本由 `version.properties` 和 `io.github.supermonster003.autojs6-platform-versions` 統一管理.

******

### 在地化與文件產生

******

```text
.readme/common.json
.readme/lang_*.json
.readme/template_readme.md
.readme/template_plugin_instruction.md
.changelog/lang_*.json
.changelog/template_changelog.md
.python/generate_markdown.py
app/src/main/assets/doc/CHANGELOG-*.md
app/src/main/res/raw-*/plugin_instruction.md
```

`.readme/` 與 `.changelog/` 下的語言 JSON 檔案是 README, 外掛中心說明與更新日誌的唯一文案來源. 請始終修改這些 JSON 來源檔案並重新執行 `py .python/generate_markdown.py`; 產生的 README, `plugin_instruction.md` 與更新日誌產物不得手動編輯. 執行 `py .python/generate_markdown.py --check` 可驗證全部產生的產物.

******

### 授權條款

******

專案程式碼基於 [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/LICENSE) 授權. 第三方元件及其授權條款列於 [第三方聲明](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/THIRD_PARTY_NOTICES.md).

******

### 相關連結

******

- AutoJs6 專案: https://github.com/SuperMonster003/AutoJs6
- AutoJs6 文件: https://docs.autojs6.com
- AutoJs6 討論 #577: https://github.com/SuperMonster003/AutoJs6/discussions/577
- 第三方聲明: https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/THIRD_PARTY_NOTICES.md
