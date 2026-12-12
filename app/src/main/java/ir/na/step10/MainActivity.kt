package ir.na.step10

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.TextWatcher
import android.text.Editable
import org.json.JSONArray
import org.json.JSONObject

data class InventoryQuestion(var question: String, var answer: String = "", var note: String = "")

class MainActivity : Activity() {
    private val items = mutableListOf<InventoryQuestion>()
    private lateinit var list: LinearLayout
    private lateinit var status: TextView
    private val prefs by lazy { getSharedPreferences("step10", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.layoutDirection = View.LAYOUT_DIRECTION_RTL
        loadItems()
        showScreen()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun text(value: String, size: Float = 16f): TextView = TextView(this).apply {
        text = value; textSize = size; setTextColor(0xff202124.toInt()); gravity = Gravity.RIGHT
        setPadding(dp(8), dp(8), dp(8), dp(8))
    }
    private fun showScreen() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(10), dp(14), dp(10)); setBackgroundColor(0xfff5f7fa.toInt()) }
        val banner = ImageView(this).apply {
            setImageResource(R.drawable.step10_background)
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "تصویر تراز روزانه قدم دهم"
        }
        root.addView(banner, LinearLayout.LayoutParams(-1, dp(170)))
        val header = text("تراز روزانه قدم دهم", 23f).apply { setTypeface(null, Typeface.BOLD); gravity = Gravity.CENTER }
        root.addView(header)
        root.addView(text("سازنده: عباس سجادیان", 13f).apply { gravity = Gravity.CENTER; setTextColor(0xff52647a.toInt()) })
        root.addView(text("پاسخ‌ها و توضیحات شما فقط روی همین گوشی ذخیره می‌شوند.", 13f))
        status = text("تعداد سؤال‌ها: ${items.size}", 14f)
        root.addView(status)
        val add = Button(this).apply { text = "＋ افزودن سؤال جدید"; setOnClickListener {
            items.add(InventoryQuestion("سؤال جدید"))
            saveItems(); renderQuestions()
        } }
        root.addView(add)
        val save = Button(this).apply { text = "ذخیره پاسخ‌ها"; setOnClickListener { saveItems(); status.text = "تغییرات ذخیره شد ✓" } }
        root.addView(save)
        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        renderQuestions()
    }

    private fun renderQuestions() {
        list.removeAllViews()
        status.text = "تعداد سؤال‌ها: ${items.size}"
        items.forEachIndexed { index, item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; setPadding(dp(10), dp(8), dp(10), dp(8))
                setBackgroundColor(0xffffffff.toInt())
                val p = LinearLayout.LayoutParams(-1, -2); p.setMargins(0, dp(5), 0, dp(5)); layoutParams = p
            }
            card.addView(text("سؤال ${index + 1}", 14f).apply { setTypeface(null, Typeface.BOLD) })
            val question = EditText(this).apply {
                setText(item.question); textSize = 16f; hint = "متن سؤال را وارد یا ویرایش کنید"; gravity = Gravity.RIGHT
                addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { item.question = s?.toString() ?: ""; saveItems() }
                    override fun afterTextChanged(s: Editable?) {}
                })
            }
            card.addView(question)
            val group = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL; gravity = Gravity.RIGHT }
            val yes = RadioButton(this).apply { text = "بله"; id = View.generateViewId() }
            val no = RadioButton(this).apply { text = "خیر"; id = View.generateViewId() }
            group.addView(yes); group.addView(no)
            when (item.answer) { "بله" -> group.check(yes.id); "خیر" -> group.check(no.id) }
            group.setOnCheckedChangeListener { _, checked ->
                item.answer = if (checked == yes.id) "بله" else "خیر"; saveItems()
            }
            card.addView(group)
            val note = EditText(this).apply {
                setText(item.note); textSize = 14f; hint = "توضیحات و یادداشت (اختیاری)"
                gravity = Gravity.RIGHT; minLines = 2
                addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { item.note = s?.toString() ?: ""; saveItems() }
                    override fun afterTextChanged(s: Editable?) {}
                })
            }
            card.addView(note)
            val remove = Button(this).apply { text = "حذف این سؤال"; setOnClickListener {
                items.removeAt(index); saveItems(); renderQuestions()
            } }
            card.addView(remove)
            list.addView(card)
        }
    }

    private fun saveItems() {
        val array = JSONArray()
        items.forEach { array.put(JSONObject().put("question", it.question).put("answer", it.answer).put("note", it.note)) }
        prefs.edit().putString("questions", array.toString()).apply()
    }

    private fun loadItems() {
        val raw = prefs.getString("questions", null)
        if (raw != null) {
            try {
                val array = JSONArray(raw)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    items.add(InventoryQuestion(obj.optString("question"), obj.optString("answer"), obj.optString("note")))
                }
            } catch (_: Exception) { items.clear() }
        }
        if (items.isEmpty()) repeat(40) { items.add(InventoryQuestion("سؤال ${it + 1} را اینجا بنویسید")) }
    }
}
