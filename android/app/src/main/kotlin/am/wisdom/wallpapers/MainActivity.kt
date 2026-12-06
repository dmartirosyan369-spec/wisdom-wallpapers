package am.wisdom.wallpapers

import android.app.Activity
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var preview: ImageView
    private lateinit var heading: TextView

    private fun loadPreview() {
        val day = Wisdom.dayNumber()
        heading.text = "Օր $day · Day $day"
        try {
            assets.open(Wisdom.fileName(day)).use { s ->
                val o = BitmapFactory.Options()
                o.inSampleSize = 4
                preview.setImageBitmap(BitmapFactory.decodeStream(s, null, o))
            }
        } catch (e: Exception) {
            // ignore: preview is optional
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Wisdom.prefs(this)
        val dp = resources.displayMetrics.density
        fun px(v: Int): Int = (v * dp).toInt()

        val brown = Color.parseColor("#3B2A14")
        val gold = Color.parseColor("#B88A3E")

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(px(22), px(34), px(22), px(28))
        }

        val title = TextView(this).apply {
            text = "Wisdom Wallpapers"
            textSize = 26f
            setTextColor(brown)
            gravity = Gravity.CENTER
        }
        col.addView(title)

        heading = TextView(this).apply {
            textSize = 16f
            setTextColor(gold)
            gravity = Gravity.CENTER
            setPadding(0, px(6), 0, px(14))
        }
        col.addView(heading)

        preview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        col.addView(preview, LinearLayout.LayoutParams(px(190), px(422)))

        val sw = Switch(this).apply {
            text = "Ավտոմատ փոխել ամեն օր\nChange wallpaper daily"
            textSize = 16f
            setTextColor(brown)
            isChecked = prefs.getBoolean("auto", false)
            setPadding(0, px(22), 0, px(8))
        }
        col.addView(sw, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        val labels = arrayOf(
            "Գլխավոր էկրան · Home screen",
            "Կողպէկրան · Lock screen",
            "Երկուսն էլ · Both"
        )
        val group = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        val buttons = ArrayList<RadioButton>()
        for (i in labels.indices) {
            val rb = RadioButton(this).apply {
                id = View.generateViewId()
                text = labels[i]
                setTextColor(brown)
            }
            buttons.add(rb)
            group.addView(rb)
        }
        buttons[prefs.getInt("target", 2)].isChecked = true
        col.addView(group, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        group.setOnCheckedChangeListener { _, checkedId ->
            val idx = buttons.indexOfFirst { it.id == checkedId }
            if (idx >= 0) prefs.edit().putInt("target", idx).apply()
        }

        sw.setOnCheckedChangeListener { _, on ->
            prefs.edit().putBoolean("auto", on).apply()
            if (on) {
                Wisdom.apply(this@MainActivity, Wisdom.dayNumber(), prefs.getInt("target", 2))
                Wisdom.schedule(this@MainActivity, true)
                Toast.makeText(this@MainActivity, "Միացված է · Enabled", Toast.LENGTH_SHORT).show()
            } else {
                Wisdom.cancel(this@MainActivity)
                Toast.makeText(this@MainActivity, "Անջատված է · Disabled", Toast.LENGTH_SHORT).show()
            }
        }

        val now = Button(this).apply {
            text = "Դնել այսօրվա պաստառը\nSet today's wallpaper"
            setOnClickListener {
                val ok = Wisdom.apply(this@MainActivity, Wisdom.dayNumber(), prefs.getInt("target", 2))
                Toast.makeText(
                    this@MainActivity,
                    if (ok) "Պատրաստ է · Done" else "Սխալ · Error",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.topMargin = px(18)
        col.addView(now, lp)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#F7EFD9"))
            addView(col)
        }
        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        loadPreview()
        if (Wisdom.prefs(this).getBoolean("auto", false)) {
            Wisdom.catchUp(this)
            Wisdom.schedule(this, false)
        }
    }
}
