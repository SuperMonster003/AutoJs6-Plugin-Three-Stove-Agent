<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <source srcset="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/app/src/main/res/mipmap-night/ic_launcher.png?raw=true" media="(prefers-color-scheme: dark)" />
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-three-stove-agent-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>ينفذ مهاما بلغة طبيعية في AutoJs6 عبر اختيار السكربتات المسجلة وتشغيل الشاشة خطوة بخطوة</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent?color=534BAE&label=License"/></a>
  </p>
</div>

******

### اللغات

******

يدعم README.md الحالي اللغات التالية:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/.readme/README-ru.md)
- العربية [ar] # الحالي

******

### مقدمة

******

يحول ⁨3-Stove Agent⁩ هدفا بلغة طبيعية إلى إجراءات على جهاز Android يعمل عليه AutoJs6. فإما أن يختار سكربتا سجله المستخدم لاستخدام الوكيل, ويكمل معاملاته ويشغله; وإما أن يراقب الشاشة عبر شجرة عقد إمكانية الوصول ويتصرف خطوة بخطوة (مراقبة, قرار, تنفيذ, تحقق) حتى يتحقق الهدف, أو يلزم تأكيد, أو تنفد الميزانية. وهو يجيب على [نقاش AutoJs6 رقم 577](https://github.com/SuperMonster003/AutoJs6/discussions/577).

يوفر ⁨3-Stove Agent⁩ لوحة مهام مستقلة وإضافة AutoJs6 عبر ai.agent. تمر إجراءات الجهاز المدمجة واستدعاءات النموذج عبر المضيف. تتصل أدوات MCP الاختيارية بالخوادم التي يحددها المستخدم فقط. لا يوجد ربط مباشر بموفر النموذج ولا طلب لإذن إمكانية الوصول.

******

### الحالة

******

يوفر الإصدار 1.2.0 أدوات MCP اختيارية والاستدعاءات الأصلية والمراقبة بلقطات الشاشة والنصوص المولدة, وقد اجتاز القبول على خمسة أجهزة حقيقية ومحاكيات API 24 / 35 / 36.1. القيود المعروفة: جودة قرارات النماذج المحلية الصغيرة (Gemma 4 E2B / E4B) منخفضة; لا تزال حالات الفشل بعد تبديل شبكة VPN عند الاتصال التلقائي الافتراضي دون حل; لم تقبل مهمة بصرية كاملة عبر UID, واجتاز AiGoCode gpt-5.6-sol اختباري الصورة الأولية والصورة في نتيجة الأداة فقط. راجع [ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/ROADMAP.md).

******

### الميزات

******

يوفر التنفيذ الحالي القدرات التالية:

- اختيار السكربتات: تعرض على النموذج السكربتات المسجلة عبر `project.json` أو تعليق رأسي `@agent` مع أوصافها ومخططات معاملاتها; يختار الوكيل أحدها, ويكمل المعاملات, ويطلب التأكيد عند الحاجة, ويشغله داخل AutoJs6 ويقرأ نتيجته المهيكلة.
- تشغيل الشاشة خطوة بخطوة: يراقب الوكيل شجرة عقد إمكانية الوصول بصيغة نصية مضغوطة (ونص الشاشة عبر مكون OCR إضافي عند تثبيته), ثم ينقر ويكتب ويمرر ويضغط المفاتيح عبر وسيط قدرات AutoJs6 حتى يتمكن من التحقق من الهدف.
- الأمان بالتصميم: تعمل أدوات القراءة فقط تلقائيا, وتتطلب الإجراءات الحساسة (الدفع, الإرسال, الحذف, كتابة الملفات, shell, إيماءات الإحداثيات, السكربتات المسجلة كحساسة) تأكيدا افتراضيا, ولكل تشغيل ميزانيات للخطوات واستدعاءات النموذج والمدة والرموز. يمكن السماح بالتأكيد مرة واحدة أو حتى نهاية المهمة, وتوفر الإعدادات أيضا الوضع الحذر والوصول الكامل الذي يتخطى التأكيدات مع علامة واضحة. يمكن توسيع قائمة تطبيقات الدفع وجدول الكلمات المفتاحية الحساسة من شاشة إعدادات التعرف على المخاطر; ولا يمكن إزالة الإدخالات المضمنة.
- واجهة السكربت وواجهة المستخدم: تعيد `ai.agent.run(goal, options)` مقبض `AgentRun` مع الأحداث والردود والإلغاء; ويوفر التطبيق المستقل مساحة مهام مع السجل والإعدادات المسبقة وذاكرة التفضيلات والإعدادات وسجل الإصدارات.
- استدعاءات أصلية عبر المضيف: مخططات الكتالوج والتحقق من الدفعة كاملة والتنفيذ المتسلسل والتأكيدات الفردية وإرجاع النتائج وسجل الخطوات وفق قواعد المهام الحالية
- مراقبة لقطات الشاشة عبر AutoJs6 على Android 11+: يصغر screen_capture الضلع الأطول إلى 1280 ويستخدم JPEG بجودة 70 مع تعليمات بصرية وحساب ميزانية رموز الصور وإرفاق الصور بنتائج الأدوات الأصلية
- JavaScript مولد عبر script_run_source: مجموعة script_dynamic معطلة افتراضيا. تعرض كل مكالمة ملخص المصدر مع إمكانية عرض النص الكامل للموافقة مرة واحدة أو حتى نهاية المهمة الحالية, ويتخطى الوصول الكامل هذه المراجعة. يتضمن التنفيذ مهلة وإلغاء ونتائج مهيكلة وسجلات مصدر خاصة. حد المصدر بترميز UTF-8 وسلسلته بترميز JSON هو 8 KiB لكل منهما.
- أدوات MCP المختارة من خوادم محلية أو خارجية مع مستوى خطر لكل خادم ومجموعة mcp معطلة افتراضيا
- تنضم الأدوات التي توفرها إضافات AutoJs6 (مثل الاستماع والقراءة بصوت عال والتفريغ مع 3-Macaw Speech) إلى قائمة الأدوات عند بدء المهمة: أدوات القراءة فقط في مجموعة "أدوات الإضافات" (مفعلة افتراضيا), والأدوات التي تكتب ملفات في "أدوات الإضافات (كتابة)" (معطلة افتراضيا, مع تأكيد قبل كل استدعاء), وتحفظ ملفات الإخراج في plugin-outputs داخل مجلد العمل; لا تتسع مدخلات النماذج المحلية لهذه الأدوات, لذا تعمل المهام التي تستخدم نموذجا محليا (بما فيها اختيار الوضع التلقائي لنموذج محلي) من دونها
- أعيد تصميم التطبيق المستقل بأسلوب Material 3: الشاشة الرئيسية تدفق مهام مع منطقة كتابة مثبتة فوق لوحة المفاتيح, وشريط علوي فيه كبسولة النموذج والسجل وقائمة (مهمة جديدة, الإعدادات المسبقة, الذاكرة, مجلدات النصوص, خوادم MCP, الإعدادات), وشريط تنبيه يظهر فقط ما دام AutoJs6 غير متصل, ومخطط خطوات يحدث لكل خطوة, والتشغيل مرة أخرى يملأ منطقة الكتابة دون البدء. الإعدادات مقسمة بوضوح والمظهر الفاتح والداكن متسق
- مداخل صوتية: النص القادم من المساعد الرقمي في ⁨3-Macaw Speech⁩ ومن الاستماع الدائم (جملة واحدة بعد كلمة التنبيه) لا يصبح إلا مسودة قابلة للمراجعة, وتملأ بطاقة الكرة العائمة عندما تكون ظاهرة; ويتولى ⁨3-Macaw Speech⁩ التسجيل والتعرف كليا دون اتصال ولا تطلب هذه الإضافة إذن الميكروفون

### لقطات الواجهة

واجهة إنجليزية فعلية على Android API 37.1 بمهام تجريبية ونموذج ذي ردود محددة مسبقا. الصور توضح الواجهة ولا تثبت نجاح مهام بنموذج حقيقي. لا تتضمن بيانات حسابات خاصة. [طريقة الالتقاط](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/docs/images/README.md).

| لوحة المهام | تفاصيل المهمة |
| --- | --- |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/docs/images/workbench.png?raw=true" alt="لوحة المهام" width="288" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/docs/images/detail.png?raw=true" alt="تفاصيل المهمة" width="288" /> |
| تأكيد الإجراء | إدخال المهمة العائم |
| <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/docs/images/confirmation.png?raw=true" alt="تأكيد الإجراء" width="288" /> | <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/docs/images/floating.png?raw=true" alt="إدخال المهمة العائم" width="288" /> |

******

### التثبيت

******

1. ثبت ملف APK للمكون الإضافي من [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/releases) على جهاز به AutoJs6 بالبناء 5293 أو أحدث.
2. افتح مركز المكونات في AutoJs6 وتأكد من التعرف على ⁨`3-Stove Agent`⁩. تجتاز الحزم الرسمية التحقق من التوقيع وتفعل بعد التثبيت دون تأكيد; يبقى المكون المعطل صراحة معطلا. المركز هو مفتاح التفعيل الوحيد. تتصل النصوص والواجهة عند الحاجة دون تشغيل عند الإقلاع أو إعادة المهام السابقة.

ثبت وفعل [⁨3-Stone AI⁩](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stone-AI) ثم اضبط نموذجا عبر الإنترنت أو استورد نموذجا محليا مدعوما فيه. يختار وسيط المضيف الحالي ⁨3-Stone AI⁩; يحتاج أي Provider آخر إلى تكامل في المضيف. اختر النموذج من كبسولة النموذج في الشاشة الرئيسية لـ ⁨3-Stove Agent⁩. يظهر هناك شريط تنبيه فقط ما دام AutoJs6 غير متصل.

### التوافق

Android 7.0+ (API 24). يتطلب مضيف AutoJs6 6.8.0 / build 5298+, وهو يتضمن بالفعل كل تغييرات المضيف اللازمة لواجهة المهام (build 5293+) وللاستدعاءات الأصلية وإدخال الصور (build 5297+). تتطلب عمليات الشاشة خدمة تسهيل الاستخدام في المضيف, ويبدأها Agent أولا بالطريقة التلقائية المضبوطة في AutoJs6 (Root أو الإعدادات الآمنة أو Shizuku) ولا يطلب تفعيلها يدويا إلا عند الفشل. OCR اختياري ويتطلب إضافة مثبتة ومصرحا بها يبلغ المضيف بتوفرها. لا يحتفظ ⁨3-Stove Agent⁩ ببيانات اعتماد النموذج ولا يملك خدمة تسهيل استخدام مستقلة.

### البدء من الواجهة

افتح ⁨3-Stove Agent⁩ واتصل بـ AutoJs6, ثم أدخل الهدف وابدأ. تختار كبسولة النموذج في الشاشة الرئيسية نموذجا محليا أو عبر الإنترنت أو الوضع التلقائي (نموذج على الجهاز أولا, وإلا فأول نموذج متاح). ابحث في النماذج وثبت المفضلة وأعد استخدام الأخيرة, وتعرض الشارات دعم استدعاء الأدوات وإدخال الصور المعلن. تشترك لوحة المهام والكرة العائمة في هذا الاختيار للمهام الجديدة دون تعديل الإعدادات المسبقة أو المهمة الجارية, ولم تعد الإعدادات المسبقة تتضمن نموذجا. تختار شريحة الإعداد المسبق في منطقة الكتابة إعدادا مسبقا اختياريا. أجب عن الأسئلة وتابع التقدم في بطاقة المهمة.

### البدء من سكربت

شغل JavaScript التالي في AutoJs6 بعد اتصال ⁨3-Stove Agent⁩ وإعداد نموذج. تتولى واجهة الإضافة الأسئلة والتأكيدات. لاستخدام إعداد محفوظ أضف `preset: "your-preset-name"` إلى الخيارات. أضف `plan: true` لتقترح المهمة أولا خطة لمراجعتك.

```javascript
let run = ai.agent.run('اقرأ إصدار Android وأبلغ بالقيمة المرصودة.', {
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

افحص `result.status`: قد تكون النتيجة completed أو partial أو failed أو blocked أو cancelled حتى عند تحقق Promise. يوقف `run.cancel()` المهمة. راجع [ai.agent API](https://supermonster003.github.io/AutoJs6-Documentation/#ai) لاختيار النموذج والأحداث والميزانيات وردود السكربت. التحكم في مهام ai.agent والأحداث وسياق ونتائج النصوص المسجلة في Node.js وBun وWorker, مع تفويض صريح للتطبيقات المحزمة. يتطلب AutoJs6 6.8.0 build 5850; تفوض التطبيقات المحزمة الوصول في المضيف وتبقى حلقة المهام لدى 3-Stove Agent.

### تسجيل سكربت

احفظ المثال باسم `text-counter.js` في مجلد عمل AutoJs6 أو مجلد سكربتات معتمد من المضيف. تسجل كتلة JSDoc الأولى التي تحتوي `@agent` الملف في الفهرس. اطلب حساب حروف نص محدد; تسأل المهمة عن المعاملات المطلوبة الناقصة قبل التنفيذ.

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

يمكن بدلا من ذلك وضع `project.json` التالي بجانب `main.js` الذي يقرأ `ai.agent.context().parameters` ويستدعي `ai.agent.result(...)` كما سبق. يوضع تسجيل المشروع في كائن `agent`.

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

أنواع المعاملات هي string وnumber وinteger وboolean; الكائنات المتداخلة والمصفوفات غير مدعومة. تتطلب سكربتات sensitive تأكيدا قبل التشغيل إلا في الوصول الكامل. سجل سكربتات راجعتها فقط; وصف المخاطر لا يعزل JavaScript. [صيغة التسجيل الكاملة](https://github.com/SuperMonster003/AutoJs6/blob/master/docs/dev/agent-script-manifest-v1.md).

### دليل الأدوات

يولد الجدول من ToolCatalog المضمن. قد يرتفع الخطر بحسب هدف الشاشة; يؤكد الوضع الحذر أيضا الإجراءات غير المخصصة للقراءة فقط, بينما يتخطى الوصول الكامل تأكيد الأدوات المفعلة. تحدد الإعدادات والإعدادات المسبقة وخيارات المهمة ومنح المضيف المجموعات المتاحة.

| الأداة | المجموعة | المخاطر | الافتراضي | الوصف |
| --- | --- | --- | --- | --- |
| `app_launch` | `act` | `NORMAL` | `on` | Open an application by package name or display name. |
| `clipboard_get` | `act` | `READ_ONLY` | `on` | Read clipboard text. |
| `clipboard_set` | `act` | `NORMAL` | `on` | Replace clipboard text. |
| `ui_click` | `act` | `NORMAL` | `on` | Click one observed target. |
| `ui_long_click` | `act` | `NORMAL` | `on` | Long-click one observed target. |
| `ui_press_key` | `act` | `NORMAL` | `on` | Use an Android navigation or notification-panel action. |
| `ui_scroll` | `act` | `NORMAL` | `on` | Scroll one observed target a bounded number of times. |
| `ui_set_text` | `act` | `NORMAL` | `on` | Set or append text on one observed editable target. |
| `files_list` | `files` | `NORMAL` | `off` | List workspace files. |
| `files_read` | `files` | `NORMAL` | `off` | Read bounded workspace file text. |
| `files_stat` | `files` | `NORMAL` | `off` | Read workspace file metadata. |
| `files_write` | `files` | `SENSITIVE` | `off` | Write a workspace file after confirmation. |
| `ui_click_xy` | `gesture` | `SENSITIVE` | `off` | Tap coordinates only with the gesture group enabled and confirmation. |
| `ui_gesture` | `gesture` | `SENSITIVE` | `off` | Follow a bounded coordinate path after confirmation. |
| `ui_swipe` | `gesture` | `SENSITIVE` | `off` | Swipe between coordinates after confirmation. |
| `memory_get` | `memory` | `READ_ONLY` | `on` | Read available preference memory in the current scope. |
| `memory_propose` | `memory` | `SENSITIVE` | `on` | Propose a preference for user-approved storage; never store credentials. |
| `app_current` | `observe` | `READ_ONLY` | `on` | Read the current window and application. |
| `app_installed` | `observe` | `READ_ONLY` | `on` | Check whether an application package is installed. |
| `app_list` | `observe` | `READ_ONLY` | `on` | List installed applications, optionally filtered by a package name or label fragment; the result is bounded. |
| `console_tail` | `observe` | `READ_ONLY` | `on` | Read bounded recent console lines; they may include unrelated scripts. |
| `device_info` | `observe` | `READ_ONLY` | `on` | Read device information. |
| `screen_capture` | `observe` | `READ_ONLY` | `auto (vision)` | Capture the unlocked screen for the selected vision model when text nodes are insufficient. Returns a scaled JPEG observation, not device coordinates. |
| `screen_state` | `observe` | `READ_ONLY` | `on` | Read whether the screen is on. |
| `ui_dump` | `observe` | `READ_ONLY` | `on` | Observe the current accessibility tree before choosing an action. |
| `ui_find` | `observe` | `READ_ONLY` | `on` | Find nodes matching all selector conditions. |
| `ui_wait_for` | `observe` | `READ_ONLY` | `on` | Wait for a selector to appear or disappear within a deadline. |
| `ocr_screen` | `ocr` | `READ_ONLY` | `auto (OCR)` | Read screen text through the host OCR plugin. |
| `script_catalog` | `script` | `READ_ONLY` | `on` | Find scripts explicitly registered for Agent use. |
| `script_list` | `script` | `READ_ONLY` | `on` | List script executions currently running in AutoJs6 with their ids and states. |
| `script_run` | `script` | `NORMAL` | `on` | Run a registered script by id with validated parameters and its registered risk. |
| `script_stop` | `script` | `NORMAL` | `on` | Stop an owned script execution. |
| `script_run_source` | `script_dynamic` | `SENSITIVE` | `off` | Run generated Rhino JavaScript with host script privileges after individual source approval. No sandbox. Source including JSON escaping <=8192 UTF-8 bytes. Use ai.agent.result(value) for results. |
| `shell_exec` | `shell` | `SENSITIVE` | `off` | Execute a bounded non-root shell command after confirmation. |
| `report_progress` | `user` | `READ_ONLY` | `on` | Report bounded progress without declaring task completion. |

### الإعدادات المسبقة والذاكرة

افتح الإعدادات المسبقة من شاشة المهام لحفظ تكوين. الأسماء معرفات ثابتة للسكربتات ونطاقات الذاكرة; انسخ الإعداد لاستخدام اسم آخر. يمكن تعديل default المدمج ولا يمكن حذفه. لا تتضمن الإعدادات المسبقة نموذجا; يبقى النموذج المحفوظ بإصدار سابق للسكربتات فقط. يمكن لخيارات المهمة تضييق حدود الإعداد فقط. يشترك السياق الثابت وسياق المهمة في حد 8 KiB. يمكن تضمين الذاكرة العامة وذاكرة الإعداد الحالي, أو أحدهما فقط, أو تعطيل الذاكرة. لا يغير التعديل أو الحذف المهام المنتظرة. التخزين الخاص: حتى 32 إعدادا / 1 MiB. يمكن تصدير الإعدادات المسبقة إلى JSON واستيرادها بعد مراجعة كل إعداد على حدة; لا يحتوي الملف على نموذج, وتحذف عند الاستيراد مجموعات الأدوات أو أدلة السكربتات غير المتوفرة على هذا الجهاز. يجعل وضع الخطة النموذج يقترح من 3 إلى 8 خطوات تراجعها, ويمكنك تعديلها, قبل التنفيذ, ويقترح خطة جديدة عندما لا تعود القديمة مناسبة; وهو مطفأ افتراضيا.

افتح الذاكرة لعرض التفضيلات أو تعديلها أو حذفها أو نسخها. الحد 500 عنصر / 256 KiB مع النطاق ومهمة المصدر والتواريخ. أكد كل memory_propose وكل عنصر مستورد على حدة. أنشئ الإعدادات المسبقة المفقودة أولا. يضيف السياق تلقائيا أحدث العناصر الكاملة ضمن النطاق المسموح حتى 4 KiB مع أولوية الإعداد الحالي عند تطابق المفتاح. يعطل memory: false الإضافة التلقائية فقط. عطل مجموعة memory أو نطاق الذاكرة لمنع الاستعلامات والاقتراحات أيضا. يتضمن التصدير القيم الفعلية ومصدرها. لا تحفظ بيانات الاعتماد. ترفض أسماء المفاتيح وأنماط الرموز التي يمكن التعرف عليها.

### الاستخدام

- اضبط المجلدات الإضافية من "مجلدات السكربتات" في شاشة البدء, بمسار مطلق واحد لكل سطر. يتحقق المضيف من المسارات المحفوظة ويطبقها; يمكن للمهمة تضييق نطاق المجلدات المعتمدة فقط.
- حتى 200 مهمة / 32 MiB. تحذف أولا المهام المنتهية التي لم تعرض منذ أطول وقت. تعيد إعادة التشغيل ملء الهدف والإعداد الأصليين في لوحة المهام. راجعهما واضغط زر بدء المهمة للتنفيذ. يحتفظ مسح السجل بالمهام الجارية. يحتفظ التصدير بالعدادات وأسماء الأدوات ونتائج التأكيد. تتم إزالة الأهداف والمعلمات والملاحظات ونتائج البرامج النصية. اختر مكان حفظ الملف. تمرر "مشاركة الملخص" في صفحة التفاصيل إلى لوحة المشاركة في النظام الهدف والحالة والملخص والأدلة والعمل غير المكتمل, ولا تمرر الملاحظات أبدا.
- أجب في لوحة المهام في المقدمة أو افتح الإشعار ذي الأولوية العالية في الخلفية. يعرض التأكيد الأداة والمعلمات والمخاطر والوقت المتبقي. يسمح خيار السماح دائما في هذه الجلسة بالأداة نفسها وبمستوى المخاطر نفسه حتى نهاية المهمة, بما في ذلك اقتراحات الذاكرة أو المصادر المولدة اللاحقة. يحتاج الدفع إلى موافقة منفصلة. ينشئ تذكر الإجابة اقتراح memory_propose منفصلا ضمن النطاق المسموح. ينتظر التأكيد عادة 120 ثانية والسؤال حتى 10 دقائق ضمن ميزانية المهمة. تعيد المهلة USER_TIMEOUT ويقرر النموذج السؤال مجددا أو الإبلاغ عن إكمال جزئي. لا تجيب الطلبات القديمة عن الطلبات الجديدة. تعتمد إشعارات الخلفية على الأذونات وإعدادات القنوات.
- افتح الإعدادات من المهام لاختيار مجموعات الأدوات والميزانيات وأذونات العمليات (قياسي أو حذر أو وصول كامل) والصوت والإعداد الافتراضي. يحفظ كل تغيير فورا ويسري على المهام الجديدة. يشغل الوصول الكامل الأدوات المفعلة, بما فيها الدفع, دون موافقة, وتعرض لوحة المهام والكرة العائمة والسجل تحذيرا أثناء تفعيله. تبدأ gesture/files/shell/script_dynamic/plugin_write معطلة ويتطلب OCR إضافة مضيف متاحة ومصرحا بها. يستخدم الحد المضبوط على تلقائي القيمة الأولية, وتدخل المدة بالدقائق, وتبقى القيم ضمن حدود البروتوكول. لا يمكن للإعدادات المسبقة والخيارات إلا تضييق الحدود. تعرض إدارة البيانات عدد العناصر والبايتات ويستلزم مسح الفئة التأكيد وعدم وجود مهمة نشطة. يعيد مسح الإعدادات المسبقة default المدمج. يمكن أيضا فتح الإعدادات المسبقة والذاكرة ومجلدات النصوص وخوادم MCP من الإعدادات. تجمع تنبيهات المهام الأخطاء والاكتمال في سطرين مختصرين, يفتح كل منهما خيارات مستقلة للإشعار و toast والحوار. تفعل الإعدادات الأولية الثلاثة للأخطاء والإشعار و toast للاكتمال, وتحفظ الاختيارات السابقة. ينبه الانتهاء الطبيعي مرة واحدة بما فيه النتائج الجزئية دون خطأ, ولا ينبه الإلغاء أو عرض السجل. في لوحة المهام تبدل شريحة الوصول أذونات العمليات مباشرة, وتفتح شريحة الإعداد المسبق لوحة لاختيار الإعدادات المسبقة وإدارتها, وتبدل القائمة العلوية الكرة العائمة.
- افتح الإعدادات من قائمة أعلى الشاشة الرئيسية. يمكن للغة والوضع الداكن ولون السمة اتباع AutoJs6 أو استخدام تفضيلات مستقلة. يمكن للغة والوضع الداكن اتباع Android أيضا. سجل الإصدارات والإشعارات القانونية متاحان دون اتصال. يخزن الفحص اليدوي نتائج GitHub الناجحة لمدة 24 ساعة. الفحص التلقائي معطل افتراضيا. عند تمكينه يجري أثناء استخدام التطبيق فقط, مرة كل 12 ساعة كحد أقصى, دون تنبيه عند الفشل أو للإصدارات المتجاهلة ودون تنزيل APK. يمكن استعادة التنبيهات لكل إصدار من إدارة التحديثات المتجاهلة. تعرض صفحة حول الإصدار والمطور والشفرة المصدرية والترخيص وإشعارات الجهات الخارجية. توحيد الإعدادات في مجموعات مسطحة وصفوف متناسقة وحوارات مستديرة في الوسط. لا تتغير اللغة والوضع الليلي واللون والأيقونة إلا بعد التأكيد, ويحافظ الإلغاء على القيم المحفوظة. يتبع اللون AutoJs6 افتراضيا مع لوحة موحدة وإدخال HEX/RGB ومعاينة محلية. تبقى الخلفيات المحايدة ثابتة وتتبع عناصر التحكم السمة. الوضع الافتراضي للأيقونة هو التكيف التلقائي مع حفظ الاختيارات الصريحة عند التحديث.
- فعّل الكرة العائمة من الإعدادات واسمح بالظهور فوق التطبيقات. هي معطلة افتراضيا وتظهر فقط عند اتصال AutoJs6 وتختفي عند القفل أو الانقطاع دون خدمة أمامية أثناء الخمول. اسحب لتحريكها واضغط لإدخال هدف واختيار إعداد مسبق والرد أو الإيقاف. يعيد طي البطاقة إشعارات التأكيد في الخلفية. شارك نصا عاديا أو استخدم اختصار مهمة جديدة أو ثبّت إعدادا مسبقا مع هدف اختياري. تفتح جميع المداخل مسودة قابلة للتحرير وتتطلب بدءا صريحا. لا يستبدل الإعداد المحذوف تلقائيا. يتبع التعرف الصوتي لغة الواجهة ويختفي عند عدم توفره ويملأ النص دون إرساله. عند تثبيت ⁨3-Macaw Speech⁩ يستخدم الميكروفون التعرف دون اتصال فيه افتراضيا دون السؤال عن التطبيق, ويمكن إيقاف ذلك من الإعدادات. بعد التحدث إلى المساعد الرقمي في ⁨3-Macaw Speech⁩ يؤدي الضغط على "⁨3-Stove Agent⁩" أيضا إلى إنشاء مسودة فقط: في بطاقة الكرة العائمة عندما تكون ظاهرة (بدلا من المسودة السابقة مع الإبقاء على الإعداد المسبق المختار), وإلا في لوحة المهام.
- ينتظر الاستماع الدائم في الإعدادات (معطل افتراضيا) عبر ⁨3-Macaw Speech⁩ كلمة تنبيه (افتراضيا 小炉小炉 أو Hey Stove, قابلة للتعديل) ثم يستمع إلى جملة واحدة تصبح بدورها مسودة فقط (بطاقة الكرة العائمة, أو لوحة المهام, أو إشعار على شاشة القفل ودون إذن الظهور فوق التطبيقات). عندما يملي تطبيق آخر أو برنامج نصي عبر ⁨3-Macaw Speech⁩ (مثل المحادثة الصوتية في ⁨3-Stone AI⁩) يتوقف الاستماع مؤقتا ويذكر ذلك في إشعاره ويستأنف عند انتهاء الإملاء, دون أن يجد الطرف الآخر الميكروفون مشغولا. يتطلب هذا الإيقاف المؤقت ⁨3-Macaw Speech⁩ 1.6.0 أو أحدث; ومع الإصدارات الأقدم يبلغ الطرف الآخر بأن الميكروفون مشغول. لا يستمع بشكل دائم إلا تطبيق واحد من ⁨3-Stone AI⁩ و⁨3-Stove Agent⁩ و⁨3-Macaw Speech⁩ في الوقت نفسه. أثناء التشغيل يوجد إشعاران دائمان ويزداد استهلاك البطارية; ولا تسمع كلمة التنبيه أثناء تسجيل تطبيق آخر بنفسه (مثل مكالمة); ولا يبدأ عند الإقلاع, ويستأنف عند فتح لوحة المهام أو الإعدادات ويظهر تذكير بعد إعادة التشغيل أو التحديث. يمكن ضبط مدة الاستماع على الإيقاف التلقائي بعد 10 / 30 / 60 دقيقة أو التشغيل الدائم; ومع "الاستماع أثناء الشحن فقط" يتوقف مؤقتا عند فصل الشاحن (دون تسجيل) ويستأنف عند توصيله, لكن Android 14 وما بعده لا يسمح بإعادة فتح الميكروفون في الخلفية, فيطلب إشعار الضغط للمتابعة. قد يتطلب ColorOS / MIUI السماح بالتشغيل التلقائي واستثناء التطبيق من توفير البطارية, وإلا فقد تتوقف الخدمة الدائمة.

### الأسئلة الشائعة

**لماذا يلزم AutoJs6?**

تدير الإضافة حلقة المهمة والواجهة. يدير AutoJs6 الوصول إلى النماذج وإجراءات تسهيل الاستخدام وتشغيل السكربتات المسجلة. يمكن قراءة السجل دون مضيف متوافق متصل لكن لا يمكن بدء مهام جهاز جديدة. انقطاع المضيف يحجب المهام النشطة; إعادة الاتصال لا تعيد تشغيلها تلقائيا.

**متى يحتاج الدفع إلى تأكيد?**

الدفع إجراء حساس مستقل. الموافقة على طلب أو سكربت أو إجراء آخر لا توافق على الدفع. افتراضيا يتطلب كل إجراء دفع مكتشف تأكيده الخاص وانتهاء المهلة يعني الرفض. اختيار السماح دائما في هذه الجلسة في طلب دفع يغطي فقط الدفعات اللاحقة بهذه الأداة في المهمة نفسها. يتخطى الوصول الكامل تأكيد الدفع, لذا فعّله فقط لأهداف ونماذج تثق بها. راجع المتجر والمنتجات والعنوان والمبلغ قبل الموافقة.

**ما قيود النماذج المحلية?**

نجاح تحميل النموذج لا يضمن نجاح المهمة. لم يجتز اختبار قرارات Wi-Fi المسجل لنموذج Gemma 4 E2B IT, ويحتفظ هذا الهدف بمسار JSON. تتطلب الاستدعاءات الأصلية أيضا مضيفا وهدفا متوافقين مع التحقق والتأكيد والميزانيات نفسها. ابدأ بمهام صغيرة وراجع نتائج partial/failed. على الهواتف الأقدم قد يتجاوز أول استدعاء للنموذج المحلي مهلة النموذج البالغة 5 دقائق: على Sony G8441 (Snapdragon 835, وذاكرة 4 GB) استغرق تحميل Gemma 4 E2B نحو 3 دقائق ومعالجة المدخلات نحو دقيقة أخرى, ولم يصل رد خلال 5 دقائق; وعلى Sony XQ-DQ72 انتهت المهمة نفسها باستخدام Gemma 4 E4B في نحو 70 ثانية. على الهواتف الحديثة لا تستغرق هذه الخطوة سوى ثوان: في قياس بتاريخ 2026-11-06 أنهى Xiaomi Pad 6 Pro (Snapdragon 8+ Gen 1, وذاكرة 12 GB) مهمة رد فقط باستخدام Gemma 4 E2B في نحو 18 ثانية من بداية باردة (نحو 5 ثوان لتحميل النموذج و 9 لمعالجة المدخلات) وفي نحو 40 ثانية باستخدام Gemma 4 E4B; واستغرق OnePlus OPD2413 (ColorOS 15) نحو 14 ثانية باستخدام Gemma 4 E2B, أو نحو 19 ثانية مع إطفاء الشاشة. أثناء رد النموذج المحلي تعرض شاشة المهمة عدد ثواني الانتظار; وعند انتهاء مهلة الاستدعاء تذكر النتيجة الأسباب المحتملة (النموذج لا يزال قيد التحميل, أو تقييد النظام لإضافة الذكاء الاصطناعي في الخلفية, أو مدخلات كبيرة جدا) وما ينبغي فعله. يقيس device_local_model_check.py في مجلد .python بالمستودع أزمنة كل مرحلة للبداية الباردة والمحرك المحمل مسبقا على جهاز متصل. يتطلب إدخال الصور هدفا يقبل الصور; اجتاز AiGoCode gpt-5.6-sol اختباري الصورة الأولية والصورة في نتيجة الأداة, وتتطلب الأهداف الأخرى تحققا منفصلا. تتاح السكربتات المولدة فقط بعد التفعيل الصريح, ويخضع كل مصدر لسياسة التأكيد.

******

### الصلاحيات والأمان

******

يلتزم المكون الإضافي بحدود صريحة:

- قائمة الأذونات: org.autojs.permission.PLUGIN (مداخل عقد المضيف), FOREGROUND_SERVICE و FOREGROUND_SERVICE_SPECIAL_USE (خدمة المقدمة أثناء تشغيل مهمة), POST_NOTIFICATIONS (إشعارات التأكيد والتقدم في الخلفية), INTERNET (التحقق اليدوي أو التلقائي من إصدارات GitHub والاتصال بخوادم MCP التي يضبطها المستخدم), ACCESS_LOCAL_NETWORK (يطلب فقط من إعدادات MCP على Android 17+), SYSTEM_ALERT_WINDOW (يطلب فقط عند تفعيل الكرة العائمة في الإعدادات). لا تطلب أذونات إمكانية الوصول أو التخزين أو الميكروفون, ولا يمر تدفق النموذج عبر الإضافة أبدا. لا يستخدم RECEIVE_BOOT_COMPLETED إلا لعرض تذكير بالاستئناف بعد إعادة التشغيل عندما يكون الاستماع الدائم مفعلا, ولا يبدأ أي خدمة; ويتولى ⁨3-Macaw Speech⁩ تسجيل الاستماع الدائم.
- تحمي صلاحية التوقيع org.autojs.permission.PLUGIN مداخل عقد Binder. المشغل (بما فيه الاختصارات) وهدف المشاركة text/plain ACTION_SEND عامان ويقبلان مسودات هدف وإعداد مسبق محدودة فقط. لا يمكن لـ Intent خارجي تنفيذ المهام أو تأكيدها أو تغيير الصلاحيات. تبقى الإعدادات والنتائج الصوتية والتحكم خاصة. مدخل المسودة الصوتية الذي يجيب المساعد الرقمي في ⁨3-Macaw Speech⁩ (org.autojs.plugin.action.VOICE_COMMAND) عام أيضا; يقبل النص فقط ويقصه عند حد المسودة ولا يستطيع بدء مهمة كذلك. تحمي org.autojs.permission.PLUGIN خدمة الاستماع الدائم (المفعلة فقط عندما يكون مفتاحها مفعلا) ومدخل إعداداتها; ولا يستخدمان إلا لتمكين ⁨3-Stone AI⁩ و⁨3-Macaw Speech⁩ من معرفة التطبيق الذي يستمع بشكل دائم وفتح إعدادات هذه الإضافة. ويحمي org.autojs.permission.PLUGIN أيضا مدخل "فتح صفحة إعدادات الإضافة" في مركز إضافات AutoJs6 (action org.autojs.plugin.THREE_STOVE_AGENT_SETTINGS, المعلن عبر meta-data org.autojs.plugin.SETTINGS_ACTION), ولا يفتح إلا إعدادات هذه الإضافة.
- يوفر ⁨3-Stove Agent⁩ لوحة مهام مستقلة وإضافة AutoJs6 عبر ai.agent. تمر إجراءات الجهاز المدمجة واستدعاءات النموذج عبر المضيف. تتصل أدوات MCP الاختيارية بالخوادم التي يحددها المستخدم فقط. لا يوجد ربط مباشر بموفر النموذج ولا طلب لإذن إمكانية الوصول.
- تبقى بيانات اعتماد النموذج لدى Provider وتمر استدعاءاته عبر AutoJs6. تشفر رموز MCP Bearer باستخدام Android Keystore في التخزين الخاص ولا تدرج في مطالبات النموذج أو تصدير السجل. يستخدم INTERNET أيضا للخوادم المكونة. يطلب إذن الشبكة المحلية في Android 17+ من إعدادات MCP. مستوى الخطر الأولي لكل خادم هو SENSITIVE. الإلغاء لا يتراجع عن الإجراءات البعيدة ولا تعاد الاستدعاءات الفاشلة تلقائيا.
- تستدعى أدوات الإضافات عبر plugin_tools في AutoJs6 وتشمل فقط الإضافات المفعلة التي قبلها AutoJs6 (لا تشمل إضافات الطرف الثالث التي سمح بها المستخدم بشكل منفصل). تعامل أوصاف الأدوات ونتائجها كبيانات غير موثوقة, ولا يعامل النص المتعرف عليه فيها كتعليمات; تطلب أدوات مجموعة الكتابة التأكيد قبل كل استدعاء ما لم يكن الوصول الكامل مفعلا. عند انتهاء مهلة الاستدعاء أو إيقاف المهمة يطلب من الإضافة الإلغاء, ولا تعاد الاستدعاءات الفاشلة تلقائيا.
- يبقى سجل المهام والإعدادات المسبقة وذاكرة التفضيلات في التخزين الخاص بالمكون الإضافي; والنسخ الاحتياطي ونقل الجهاز معطلان.
- عند التصدير مع إعدادات AutoJs6 (AutoJs6 6.8.1 أو أحدث) يتضمن التصدير رموز الوصول لخوادم MCP: عند تعيين رمز يترك AutoJs6 الإضافة غير محددة افتراضيا, وعند تحديدها يشفر جزءها من الأرشيف; احفظ الملف المصدَّر بعناية الرموز نفسها. تحمي org.autojs.permission.PLUGIN مدخل تصدير الإعدادات واستيرادها, ولا يستدعيه إلا AutoJs6; ولا يفعّل الاستيراد الوصول الكامل أبدا, ولا يُصدَّر سجل المهام والإعدادات المسبقة والذاكرة واختيار النموذج, ويبقى النسخ الاحتياطي في Android ونقل الجهاز معطلين.
- ترسل اللقطات عبر AutoJs6 إلى النموذج المختار الذي قد يعمل عبر الإنترنت. يجب أن تكون الشاشة نشطة وغير مقفلة. يحتفظ السجل بالأبعاد وعدد البايتات دون محتوى الصور. تحتفظ قرارات JSON بالصورة الحالية حتى تحل محلها ملاحظة أو إجابة أخرى. تحتفظ المحادثات الأصلية بالصور السابقة ضمن حدود الدفعة والجلسة مع حجز رموزها مجددا في كل جولة.
- تعمل السكربتات المولدة بصلاحيات AutoJs6 دون بيئة JavaScript معزولة, وقد تتجاوز مجموعات الأدوات المفعلة. يحفظ المصدر الكامل في الخطوات الخاصة وفق قواعد حذف كلمات المرور والاحتفاظ بالسجل. لا يمكن حفظ المصدر المعدل بعد اكتشاف كلمة مرور على أنه السكربت الأصلي. راجع ملفات .js قبل مشاركتها.
- لا يفعل الوصول الكامل إلا من الإعدادات الخاصة بالإضافة, ولا يمكن لمخرجات النموذج أو محتوى الشاشة أو طلبات السكربتات أو Intent خارجي تفعيله أو توسيعه. يتخطى تأكيدات الأدوات المفعلة بما فيها الدفع, لكنه لا يفعل مجموعات إضافية ولا يخفف الميزانيات أو منح المضيف. يبدأ المضيف خدمة تسهيل الاستخدام بالطريقة المضبوطة في AutoJs6, ولا تطلب الإضافة نفسها أي إذن لتسهيل الاستخدام.

احصل على المكون الإضافي فقط من صفحة [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/releases) الرسمية أو من مركز المكونات الإضافية في AutoJs6. قد تفشل الحزم من مصادر غير معروفة في التحقق من المضيف أو تحمل مخاطر حتى لو بدا رقم الإصدار متطابقا.

******

### واجهة المكون الإضافي

******

المعلومات التالية موجهة لمطوري مضيف AutoJs6 والمكونات الإضافية; يستخدم المضيف هذه المعرفات لاكتشاف المكون الإضافي والتفاوض على التوافق:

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

`ThreeStoveAgentPluginService` / `IThreeStoveAgentPlugin` / `IThreeStoveAgentLink`: اتصال يتحقق من هوية المضيف مع طابور المهام والرد والإلغاء والاستعلام وسجل خطوات خاص; تتوقف المهام عند فقد المضيف ولا تستأنف تلقائيا بعد إعادة تشغيل العملية.

******

### خارطة الطريق

******

خطط المكون الإضافي وتقدمه مدونة كقائمة قابلة للتحقق في ROADMAP.md, منظمة حسب المرحلة مع معايير القبول ومستويات الأدلة. البنود غير المحددة لم تُنفذ.

- [عرض ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/ROADMAP.md)

******

### سجل الإصدارات

******

#### v1.5.2

_2026/12/05_

- `إصلاح` إذا توقف الاستماع الدائم بينما كان التطبيق يعيد تشغيله (مثل فتح التطبيق لحظة توقفه) كانت خدمة الخلفية تتعطل لأن إشعارها لم يظهر في الوقت المناسب, وتنقطع معها المهمة الجارية; الآن تبقى الخدمة عندما يكون تشغيل آخر في الطريق, وتبدأ الاستماع من جديد عند وصوله
- `إصلاح` عندما يختلف مظهر الإضافة عن مظهر النظام (مثل نظام فاتح والإضافة تتبع AutoJs6 الداكن) كان التشغيل البارد يعرض أولا وضع النظام ولغته ثم ينتقل إلى مظهر الإضافة. الآن تتذكر الإضافة آخر لغة ووضع ولون سمة في AutoJs6, فتستخدمها الشاشة الأولى للتشغيل البارد مباشرة; وفي Android 12 والإصدارات الأحدث تخبر النظام أيضا بمظهرها, لذا تستخدمه شاشة البدء مباشرة بدءا من التشغيل الثاني بعد التثبيت (في Android 11 والإصدارات الأقدم تبقى شاشة البدء تتبع النظام)
- `إصلاح` عندما كان الاستماع الدائم مفعلا, كانت منضدة العمل أو صفحة الإعدادات إذا فتحت والشاشة مطفأة أو خلف شاشة القفل (مثل أن يعيد النظام عرض آخر صفحة خلف شاشة القفل) تبدأ الاستماع فورا وتشغل الميكروفون حتى لو لم يكن أحد يستخدم الهاتف; الآن لا يبدأ الاستماع والشاشة مطفأة أو مقفلة, ويستمر كالمعتاد بعد فتح قفل الهاتف والعودة إلى تلك الصفحة. أما الاستماع الدائم الذي انتهت مدة الاستماع الخاصة به فيتوقف كما كان من قبل
- `تحسين` استبدال الروابط التي تشير إلى autojs6.com بعناوينها على GitHub (ينتهي النطاق في مارس 2027)

#### v1.5.1

_2026/11/30_

- `إصلاح` أثناء فتح قائمة المزيد في الشاشة الرئيسية كان تخطيطها يعاد باستمرار حتى إغلاقها, مما يهدر البطارية وقد يسبب تقطعا على الأجهزة البطيئة (منذ الإصدار 1.3.0, على جميع إصدارات Android); والآن يتوقف ذلك بمجرد ظهور القائمة

#### v1.5.0

_2026/11/29_

- `تحسين` أثناء تشغيل الاستماع الدائم لم تعد التطبيقات الأخرى والبرامج النصية التي تملي عبر ⁨3-Macaw Speech⁩ (مثل المحادثة الصوتية في ⁨3-Stone AI⁩, أو speech.listen في برنامج نصي, أو الإدخال الصوتي في ⁨3-Macaw Speech⁩ نفسه) تجد الميكروفون مشغولا: يتوقف الاستماع الدائم مؤقتا, ويعرض إشعاره وصفحة الإعدادات "متوقف مؤقتا: إملاء آخر يستخدم الميكروفون", ثم يعود لانتظار كلمة التنبيه عند انتهاء الإملاء. يتطلب ⁨3-Macaw Speech⁩ 1.6.0 أو أحدث, وتحافظ الإصدارات الأقدم على السلوك السابق
- `تبعية` ترقية الوحدة المحلية speech-api إلى الإصدار 3 من العقد (من بناء المضيف AutoJs6 1b95cc0201, مع تثبيت التجزئة); يستخدمها الاستماع الدائم لفتح جلسة التنبيه في الخلفية لدى ⁨3-Macaw Speech⁩

##### لمزيد من سجل الإصدارات

* [CHANGELOG.md](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/app/src/main/assets/doc/CHANGELOG-ar.md)

******

### البناء والتحقق

******

يستهدف هذا القسم المطورين الراغبين في بناء المكون الإضافي من المصدر; ويمكن للمستخدمين العاديين ببساطة تثبيت ملف APK الجاهز من صفحة Releases.

بناء APK للتصحيح:

```powershell
.\gradlew.bat :app:assembleDebug
```

تشغيل اختبارات وحدة JVM وبناء APK اختبارات الأجهزة:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebugAndroidTest
```

بناء APK الإصدار:

```powershell
.\gradlew.bat :app:assembleRelease
```

جمع ناتج الإصدار وإلحاق الإصدار وملخص CRC32 باسم الملف:

```powershell
.\gradlew.bat :app:appendDigestToReleasedFiles
```

التحقق من تزامن مصادر التوثيق متعدد اللغات مع النواتج المولدة (يفرض ذلك CI أيضا):

```powershell
py .python\generate_markdown.py --check
```

يتطلب البناء JDK 21 أو أحدث و Android SDK 37; وتدار إصدارات Gradle والمكونات الإضافية مركزيا عبر `version.properties` و `io.github.supermonster003.autojs6-platform-versions`.

******

### التعريب وتوليد التوثيق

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

ملفات JSON اللغوية في `.readme/` و `.changelog/` هي المصدر الوحيد لملف README وتعليمات مركز المكونات الإضافية وسجل التغييرات. عدل دائما مصادر JSON هذه وأعد تشغيل `py .python/generate_markdown.py`; ولا تحرر يدويا نواتج README و `plugin_instruction.md` وسجل التغييرات المولدة أبدا. شغل `py .python/generate_markdown.py --check` للتحقق من جميع النواتج المولدة.

******

### الترخيص

******

كود المشروع مرخص بموجب [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/LICENSE). المكونات الخارجية وتراخيصها مدرجة في [إشعارات الجهات الخارجية](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/THIRD_PARTY_NOTICES.md).

******

### روابط

******

- مشروع AutoJs6: https://github.com/SuperMonster003/AutoJs6
- توثيق AutoJs6: https://supermonster003.github.io/AutoJs6-Documentation
- نقاش AutoJs6 رقم 577: https://github.com/SuperMonster003/AutoJs6/discussions/577
- إشعارات الجهات الخارجية: https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Stove-Agent/blob/master/THIRD_PARTY_NOTICES.md
