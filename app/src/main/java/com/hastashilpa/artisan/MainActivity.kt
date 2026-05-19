package com.hastashilpa.artisan

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.snackbar.Snackbar
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {
    private val designs = SeedData.designs
    private val products = SeedData.products
    private val materialLogs = mutableListOf<MaterialLog>()
    private val money = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showSplash()
    }

    private fun showSplash() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(color(R.color.paper))
            setPadding(dp(28), dp(28), dp(28), dp(28))
        }

        root.addView(
            TextView(this).apply {
                text = "Hasta-Shilpa"
                textSize = 34f
                setTextColor(color(R.color.deep_teal))
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
            }
        )
        root.addView(
            TextView(this).apply {
                text = getString(R.string.app_tagline)
                textSize = 17f
                setTextColor(color(R.color.muted_ink))
                gravity = Gravity.CENTER
                setPadding(0, dp(10), 0, dp(40))
            }
        )
        root.addView(
            MaterialButton(this).apply {
                text = "Enter Workshop"
                setOnClickListener { showHome() }
            }
        )

        setContentView(root)
        root.postDelayed({ showHome() }, 900)
    }

    private fun showHome() {
        val content = verticalContent("Welcome, Artisan", "Offline-ready tools for bamboo and cane craft work.")
        val grid = GridLayout(this).apply {
            columnCount = 2
            useDefaultMargins = true
        }

        val cards = listOf(
            DashboardItem("Browse Designs", "Modern bamboo and cane ideas") { showDesignFeed() },
            DashboardItem("Blueprints", "Measurements and build notes") { showDesignFeed() },
            DashboardItem("Track Materials", "Log stock and production") { showMaterialTracker() },
            DashboardItem("Price Calculator", "Estimate fair selling price") { showPriceCalculator() },
            DashboardItem("Marketplace", "Sample finished products") { showMarketplace() },
            DashboardItem("Help", "Quick tutorials and support") { showHelp() }
        )

        cards.forEach { item ->
            val dashboardCard = card {
                addView(title(item.title, 18f))
                addView(body(item.subtitle))
            }.apply {
                setOnClickListener { item.action() }
            }
            grid.addView(dashboardCard, gridParams())
        }

        content.addView(grid)
        content.addView(statusBar())
        setScreen(content)
    }

    private fun showDesignFeed(category: String = "All", query: String = "") {
        val content = verticalContent("Browse Designs", "Search by product, category, or workshop use.")
        content.addView(backButton { showHome() })

        val search = EditText(this).apply {
            hint = "Search designs"
            setSingleLine(true)
            setText(query)
            setPadding(dp(14), dp(10), dp(14), dp(10))
        }
        content.addView(search, matchWrap())

        val chipGroup = ChipGroup(this).apply {
            isSingleSelection = true
            setPadding(0, dp(12), 0, dp(8))
        }
        val categories = listOf("All", "Furniture", "Decor", "Utility", "Lighting")
        categories.forEach { label ->
            chipGroup.addView(
                Chip(this).apply {
                    text = label
                    isCheckable = true
                    isChecked = label == category
                    setOnClickListener { showDesignFeed(label, search.text.toString()) }
                }
            )
        }
        content.addView(chipGroup)

        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(list)

        fun render() {
            list.removeAllViews()
            val searchText = search.text.toString()
            val filtered = designs.filter {
                val matchesCategory = category == "All" || it.category == category
                val matchesQuery = searchText.isBlank() ||
                    it.name.contains(searchText, true) ||
                    it.category.contains(searchText, true) ||
                    it.description.contains(searchText, true)
                matchesCategory && matchesQuery
            }
            if (filtered.isEmpty()) {
                list.addView(emptyState("No matching designs", "Try a different category or search term."))
            } else {
                filtered.forEach { design ->
                    list.addView(
                        card {
                            addView(title(design.name, 19f))
                            addView(label(design.category))
                            addView(body(design.description))
                            addView(
                                MaterialButton(context).apply {
                                    text = "View Blueprint"
                                    setOnClickListener { showBlueprint(design) }
                                }
                            )
                        }
                    )
                }
            }
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = render()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        render()
        setScreen(content)
    }

    private fun showBlueprint(design: Design) {
        val content = verticalContent(design.name, "Blueprint, measurements, material list, and assembly notes.")
        content.addView(backButton { showDesignFeed() })
        content.addView(
            card {
                addView(
                    TextView(context).apply {
                        text = design.blueprintSketch
                        textSize = 16f
                        setTextColor(Color.WHITE)
                        typeface = android.graphics.Typeface.MONOSPACE
                        gravity = Gravity.CENTER
                        setPadding(0, dp(18), 0, dp(18))
                    }
                )
            }.apply { setCardBackgroundColor(color(R.color.deep_teal)) }
        )
        content.addView(detail("Dimensions", design.dimensions))
        content.addView(detail("Materials", design.materials))
        content.addView(detail("Components", design.components))
        content.addView(detail("Assembly Notes", design.notes))
        content.addView(
            MaterialButton(this).apply {
                text = "Start Material Tracking"
                setOnClickListener { showMaterialTracker(design.name) }
            }
        )
        setScreen(content)
    }

    private fun showMaterialTracker(prefill: String = "") {
        val content = verticalContent("Track Materials", "Record production and estimate bamboo stock use.")
        content.addView(backButton { showHome() })

        val productName = input("Product name", prefill)
        val units = input("Units produced", "1")
        val poles = input("Bamboo poles used", "4")
        content.addView(productName)
        content.addView(units)
        content.addView(poles)
        content.addView(
            MaterialButton(this).apply {
                text = "Save Log"
                setOnClickListener {
                    val log = MaterialLog(
                        productName = productName.text.toString().ifBlank { "Untitled product" },
                        unitsProduced = units.numberOrZero(),
                        bambooPoles = poles.numberOrZero()
                    )
                    materialLogs.add(0, log)
                    Snackbar.make(content, "Material log saved", Snackbar.LENGTH_SHORT).show()
                    showMaterialTracker()
                }
            }
        )

        content.addView(sectionHeading("Recent Logs"))
        if (materialLogs.isEmpty()) {
            content.addView(emptyState("No material logs yet", "Saved logs will appear here."))
        } else {
            materialLogs.forEach {
                content.addView(detail(it.productName, "${it.unitsProduced} units, ${it.bambooPoles} bamboo poles"))
            }
        }
        setScreen(content)
    }

    private fun showPriceCalculator() {
        val content = verticalContent("Price Calculator", "Calculate a fair price with material, labor, overhead, and margin.")
        content.addView(backButton { showHome() })

        val material = input("Material cost", "650")
        val hours = input("Labor hours", "6")
        val hourlyRate = input("Hourly rate", "120")
        val overhead = input("Overhead percent", "10")
        val margin = input("Profit margin percent", "25")
        val result = title("", 24f)

        val fields = listOf(material, hours, hourlyRate, overhead, margin)
        fields.forEach { content.addView(it) }
        content.addView(
            MaterialButton(this).apply {
                text = "Calculate Price"
                setOnClickListener {
                    val base = material.doubleOrZero() + (hours.doubleOrZero() * hourlyRate.doubleOrZero())
                    val afterOverhead = base * (1 + overhead.doubleOrZero() / 100)
                    val finalPrice = afterOverhead * (1 + margin.doubleOrZero() / 100)
                    result.text = "Suggested price: ${money.format(finalPrice.roundToInt())}"
                }
            }
        )
        content.addView(result)
        setScreen(content)
    }

    private fun showMarketplace() {
        val content = verticalContent("Marketplace", "Sample listings that show how finished products can be presented.")
        content.addView(backButton { showHome() })
        products.forEach { product ->
            content.addView(
                card {
                    addView(title(product.name, 19f))
                    addView(label(product.category))
                    addView(body(product.description))
                    addView(body("Artisan: ${product.artisanName}"))
                    addView(title(money.format(product.price), 18f))
                }
            )
        }
        setScreen(content)
    }

    private fun showHelp() {
        val content = verticalContent("Help & Tutorials", "Short guides for artisans using the app in the workshop.")
        content.addView(backButton { showHome() })
        listOf(
            "Use Browse Designs to choose a modern reference before starting work.",
            "Open Blueprint to check dimensions, material specifications, and assembly order.",
            "Track Materials after each batch so stock use remains visible.",
            "Use Price Calculator before listing a product to protect labor value.",
            "Marketplace examples show the kind of details buyers expect."
        ).forEachIndexed { index, text ->
            content.addView(detail("Step ${index + 1}", text))
        }
        setScreen(content)
    }

    private fun verticalContent(heading: String, subtitle: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(28))
            setBackgroundColor(color(R.color.paper))
            addView(title(heading, 28f))
            addView(body(subtitle))
        }
    }

    private fun setScreen(content: View) {
        setContentView(
            ScrollView(this).apply {
                setBackgroundColor(color(R.color.paper))
                addView(content)
            }
        )
    }

    private fun card(block: LinearLayout.() -> Unit): MaterialCardView {
        return MaterialCardView(this).apply {
            radius = dp(8).toFloat()
            cardElevation = dp(2).toFloat()
            strokeWidth = 1
            strokeColor = Color.argb(45, 31, 42, 36)
            setCardBackgroundColor(Color.WHITE)
            useCompatPadding = true
            val inner = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(14), dp(16), dp(14))
            }
            addView(inner)
            inner.block()
        }
    }

    private fun title(textValue: String, size: Float): TextView {
        return TextView(this).apply {
            text = textValue
            textSize = size
            setTextColor(color(R.color.ink))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setPadding(0, dp(4), 0, dp(6))
        }
    }

    private fun body(textValue: String): TextView {
        return TextView(this).apply {
            text = textValue
            textSize = 15f
            setTextColor(color(R.color.muted_ink))
            setLineSpacing(4f, 1f)
            setPadding(0, dp(2), 0, dp(8))
        }
    }

    private fun label(textValue: String): TextView {
        return TextView(this).apply {
            text = textValue.uppercase(Locale.getDefault())
            textSize = 12f
            setTextColor(color(R.color.clay))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, dp(8))
        }
    }

    private fun sectionHeading(textValue: String) = title(textValue, 21f).apply {
        setPadding(0, dp(18), 0, dp(8))
    }

    private fun detail(name: String, value: String): View = card {
        addView(title(name, 18f))
        addView(body(value))
    }

    private fun input(hintValue: String, value: String = ""): EditText {
        return EditText(this).apply {
            hint = hintValue
            setText(value)
            setSingleLine(false)
            setPadding(dp(14), dp(10), dp(14), dp(10))
        }
    }

    private fun backButton(action: () -> Unit): MaterialButton {
        return MaterialButton(this).apply {
            text = "Back"
            setOnClickListener { action() }
        }
    }

    private fun emptyState(heading: String, message: String): View = card {
        addView(title(heading, 18f))
        addView(body(message))
    }

    private fun statusBar(): View {
        return TextView(this).apply {
            text = "Offline ready - Local sample data loaded"
            textSize = 13f
            setTextColor(color(R.color.deep_teal))
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, 0)
        }
    }

    private fun matchWrap(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun gridParams(): GridLayout.LayoutParams {
        return GridLayout.LayoutParams().apply {
            width = (resources.displayMetrics.widthPixels - dp(64)) / 2
            height = ViewGroup.LayoutParams.WRAP_CONTENT
            setMargins(dp(3), dp(3), dp(3), dp(3))
        }
    }

    private fun EditText.numberOrZero(): Int = text.toString().toIntOrNull() ?: 0
    private fun EditText.doubleOrZero(): Double = text.toString().toDoubleOrNull() ?: 0.0
    private fun color(id: Int): Int = androidx.core.content.ContextCompat.getColor(this, id)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

    override fun onBackPressed() {
        showHome()
    }
}

private data class DashboardItem(
    val title: String,
    val subtitle: String,
    val action: () -> Unit
)

private data class Design(
    val name: String,
    val category: String,
    val description: String,
    val dimensions: String,
    val materials: String,
    val components: String,
    val notes: String,
    val blueprintSketch: String
)

private data class MaterialLog(
    val productName: String,
    val unitsProduced: Int,
    val bambooPoles: Int
)

private data class MarketplaceProduct(
    val name: String,
    val category: String,
    val description: String,
    val artisanName: String,
    val price: Double
)

private object SeedData {
    val designs = listOf(
        Design(
            name = "Bamboo Laptop Stand",
            category = "Utility",
            description = "Foldable angled stand for phones and laptops, designed for low material waste.",
            dimensions = "Length 32 cm, width 24 cm, rear height 13 cm, front lip 2 cm.",
            materials = "4 bamboo strips at 32 cm, 4 bamboo strips at 24 cm, 2 support dowels, natural fiber binding, wood glue.",
            components = "Top frame, rear support, cross brace, front retaining lip.",
            notes = "Cut paired strips first. Dry-fit the angle, bind the rear support, then glue and clamp for 8 hours.",
            blueprintSketch = """
                FRONT:  [========================]
                        |                      |
                        |______________________|

                SIDE:        /------------
                            /            /
                           /____________/
            """.trimIndent()
        ),
        Design(
            name = "Cane Storage Basket",
            category = "Decor",
            description = "Stackable home basket with a clean rectangular profile for modern interiors.",
            dimensions = "Length 38 cm, width 26 cm, height 22 cm.",
            materials = "Cane reed, 8 bamboo corner posts, cotton liner, natural varnish.",
            components = "Base weave, four side panels, rim band, optional liner.",
            notes = "Weave the base tightly, raise posts at corners, keep side tension even, finish with a double rim.",
            blueprintSketch = """
                TOP:    +----------------------+
                        |  woven base pattern  |
                        +----------------------+

                SIDE:   |# # # # # # # # # # #|
                        | # # # # # # # # # # |
                        +----------------------+
            """.trimIndent()
        ),
        Design(
            name = "Pendant Lamp Shade",
            category = "Lighting",
            description = "Open geometric shade that casts warm woven shadows while keeping airflow clear.",
            dimensions = "Height 28 cm, top diameter 14 cm, bottom diameter 24 cm.",
            materials = "Thin bamboo strips, two circular rings, binding wire, heat-safe bulb holder.",
            components = "Top ring, bottom ring, vertical ribs, diagonal weave.",
            notes = "Build rings first. Attach ribs with equal spacing. Keep all electrical fittings removable.",
            blueprintSketch = """
                    ________
                  /          \
                 / / / / / /  \
                /_/_/_/_/_/_/_\
            """.trimIndent()
        ),
        Design(
            name = "Modular Wall Shelf",
            category = "Furniture",
            description = "Small hexagonal shelf units that can be repeated for homes, cafes, and craft stores.",
            dimensions = "Each unit: 30 cm side-to-side, 10 cm depth.",
            materials = "Bamboo board strips, dowel pins, wood glue, wall hooks.",
            components = "Six side strips, internal divider, rear hanging brace.",
            notes = "Cut all sides at matching angles, assemble flat, add divider after the outer frame is square.",
            blueprintSketch = """
                    ______
                  /      \
                 /   __   \
                 \        /
                  \______/
            """.trimIndent()
        )
    )

    val products = listOf(
        MarketplaceProduct(
            name = "Handwoven Cane Chair",
            category = "Furniture",
            description = "Comfortable lounge chair made with traditional cane weaving and a reinforced bamboo frame.",
            artisanName = "Lakshmi Artisans Collective",
            price = 3500.0
        ),
        MarketplaceProduct(
            name = "Bamboo Desk Organizer",
            category = "Utility",
            description = "Multi-compartment organizer for notebooks, tools, and phone charging cables.",
            artisanName = "Western Ghats Bamboo Studio",
            price = 850.0
        ),
        MarketplaceProduct(
            name = "Woven Pendant Shade",
            category = "Lighting",
            description = "Lightweight shade with a natural finish and modern tapered shape.",
            artisanName = "Malnad Craft Works",
            price = 1450.0
        )
    )
}
