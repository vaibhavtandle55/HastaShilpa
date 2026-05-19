ANDROID PROJECT STATUS

This folder now contains a native Kotlin Android project for Hasta-Shilpa.

Open this directory in Android Studio, let Gradle sync, then run the `app`
configuration on an emulator or Android device. The implemented app includes:

- Splash / entry screen
- Dashboard navigation
- Design browsing with search and category chips
- Blueprint detail pages with measurements and build notes
- Material tracking form with in-session logs
- Price calculator for fair pricing
- Marketplace sample listings
- Help and tutorial content

The detailed SOP below remains as the product specification for future backend,
Room database, PDF, image, and sync enhancements.

COMPREHENSIVE SOP DOCUMENT FOR HASTA-SHILPA ANDROID APP
Standard Operating Procedure (SOP) for Development Team
Project: Hasta-Shilpa - Design Bridge for Artisans
Version: 1.0
Last Updated: May 14, 2026
Platform: Android Application

TABLE OF CONTENTS
Project Overview
Screen-by-Screen Development Guide
Screen Navigation Flow & Architecture
Frontend Development Guidelines
Backend Development Guidelines
Database Schema & Data Models
API & Integration Specifications
UI/UX Design Standards
Testing & Quality Assurance
Deployment Checklist
1. PROJECT OVERVIEW
1.1 Purpose
Hasta-Shilpa is an Android application designed to bridge traditional bamboo/cane artisan crafts with modern market demands. The app empowers artisans through design inspiration, practical business tools, and a simulated marketplace.

1.2 Core Objectives
Provide curated modern design library for bamboo/cane products
Offer detailed blueprints with measurements for precise replication
Enable material tracking and business analytics
Facilitate fair pricing through automated calculators
Create marketplace visibility for finished products
1.3 Target Users
Traditional bamboo/cane artisans in Western Ghats
Basic digital literacy level
Android smartphone users (Android 8.0+)
Limited internet connectivity
2. SCREEN-BY-SCREEN DEVELOPMENT GUIDE
SCREEN 0: SPLASH SCREEN (Entry Point)
Purpose
App initialization and branding

UI Components
text

- App logo (centered)
- App name: "Hasta-Shilpa"
- Tagline: "Design Bridge for Artisans"
- Loading indicator
- Version number (bottom)
Technical Implementation
Kotlin

// Activity: SplashActivity.kt
class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }, 2000) // 2 second delay
    }
}
Layout Requirements
Full-screen layout
Material Design 3 color scheme
Animated logo (fade-in)
Progress indicator at bottom
Backend Operations
Initialize SQLite database
Load cached design library
Check for app updates (if online)
Verify local storage permissions
SCREEN 1: HOME/DASHBOARD (Navigation Hub)
Purpose
Central navigation point to all app features

UI Components
text

Components:
1. Top AppBar
   - App logo (left)
   - Profile icon (right)
   - Title: "Welcome, Artisan"

2. Main Content Grid (2x3 layout)
   - Browse Designs (Card with icon)
   - View Blueprints (Card with icon)
   - Track Materials (Card with icon)
   - Price Calculator (Card with icon)
   - Marketplace (Card with icon)
   - Help & Tutorials (Card with icon)

3. Bottom Status Bar
   - Offline/Online indicator
   - Last sync time
Technical Implementation
Kotlin

// Activity: HomeActivity.kt
class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupNavigationCards()
        checkConnectivityStatus()
    }
    
    private fun setupNavigationCards() {
        binding.cardBrowseDesigns.setOnClickListener {
            startActivity(Intent(this, DesignFeedActivity::class.java))
        }
        binding.cardBlueprints.setOnClickListener {
            startActivity(Intent(this, BlueprintListActivity::class.java))
        }
        binding.cardMaterialTracker.setOnClickListener {
            startActivity(Intent(this, MaterialTrackerActivity::class.java))
        }
        binding.cardPriceCalculator.setOnClickListener {
            startActivity(Intent(this, PriceCalculatorActivity::class.java))
        }
        binding.cardMarketplace.setOnClickListener {
            startActivity(Intent(this, MarketplaceActivity::class.java))
        }
    }
}
XML Layout Structure
XML

<!-- activity_home.xml -->
<androidx.constraintlayout.widget.ConstraintLayout>
    <com.google.android.material.appbar.AppBarLayout>
        <com.google.android.material.appbar.MaterialToolbar
            android:id="@+id/toolbar"
            app:title="Welcome, Artisan"/>
    </com.google.android.material.appbar.AppBarLayout>
    
    <GridLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:columnCount="2"
        android:rowCount="3">
        
        <com.google.android.material.card.MaterialCardView
            android:id="@+id/card_browse_designs"
            style="@style/DashboardCard"/>
        
        <!-- Repeat for other cards -->
    </GridLayout>
</androidx.constraintlayout.widget.ConstraintLayout>
Backend Operations
Load user preferences from SharedPreferences
Count new designs since last visit
Calculate total materials logged
Display quick stats
SCREEN 2: DESIGN TREND FEED (Inspiration Hub)
Purpose
Display curated modern bamboo/cane design library

UI Components
text

1. Search Bar (top)
   - Icon: Search glass
   - Hint: "Search designs..."
   
2. Filter Chips (horizontal scroll)
   - All
   - Furniture
   - Decor
   - Utility
   - Lighting
   
3. RecyclerView (Grid Layout - 2 columns)
   Each Card Contains:
   - Product image (CardView)
   - Product name
   - Category badge
   - "View Details" button
   
4. Floating Action Button
   - Icon: Filter/Sort
Technical Implementation
Kotlin

// Activity: DesignFeedActivity.kt
class DesignFeedActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDesignFeedBinding
    private lateinit var designAdapter: DesignAdapter
    private lateinit var viewModel: DesignViewModel
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDesignFeedBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupRecyclerView()
        setupFilters()
        observeDesigns()
    }
    
    private fun setupRecyclerView() {
        designAdapter = DesignAdapter { design ->
            navigateToBlueprintView(design)
        }
        
        binding.recyclerViewDesigns.apply {
            layoutManager = GridLayoutManager(this@DesignFeedActivity, 2)
            adapter = designAdapter
            setHasFixedSize(true)
        }
    }
    
    private fun navigateToBlueprintView(design: Design) {
        val intent = Intent(this, BlueprintViewActivity::class.java)
        intent.putExtra("DESIGN_ID", design.id)
        startActivity(intent)
    }
}

// Adapter: DesignAdapter.kt
class DesignAdapter(
    private val onDesignClick: (Design) -> Unit
) : RecyclerView.Adapter<DesignAdapter.DesignViewHolder>() {
    
    private var designs = listOf<Design>()
    
    inner class DesignViewHolder(private val binding: ItemDesignCardBinding) 
        : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(design: Design) {
            binding.apply {
                textViewProductName.text = design.name
                textViewCategory.text = design.category
                
                Glide.with(itemView.context)
                    .load(design.imageUrl)
                    .placeholder(R.drawable.placeholder_design)
                    .into(imageViewProduct)
                
                root.setOnClickListener { onDesignClick(design) }
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DesignViewHolder {
        val binding = ItemDesignCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DesignViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: DesignViewHolder, position: Int) {
        holder.bind(designs[position])
    }
    
    override fun getItemCount() = designs.size
    
    fun submitList(newDesigns: List<Design>) {
        designs = newDesigns
        notifyDataSetChanged()
    }
}
XML Layout
XML

<!-- activity_design_feed.xml -->
<androidx.coordinatorlayout.widget.CoordinatorLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent">
    
    <com.google.android.material.appbar.AppBarLayout>
        <com.google.android.material.appbar.MaterialToolbar
            android:id="@+id/toolbar"
            app:title="Browse Designs"/>
            
        <com.google.android.material.textfield.TextInputLayout
            android:id="@+id/search_layout"
            style="@style/Widget.Material3.TextInputLayout.OutlinedBox"
            android:hint="Search designs...">
            
            <com.google.android.material.textfield.TextInputEditText
                android:id="@+id/edit_text_search"/>
        </com.google.android.material.textfield.TextInputLayout>
        
        <com.google.android.material.chip.ChipGroup
            android:id="@+id/chip_group_filters"
            app:singleSelection="true">
            
            <com.google.android.material.chip.Chip
                android:id="@+id/chip_all"
                android:text="All"
                android:checked="true"/>
            
            <com.google.android.material.chip.Chip
                android:id="@+id/chip_furniture"
                android:text="Furniture"/>
            
            <!-- More chips -->
        </com.google.android.material.chip.ChipGroup>
    </com.google.android.material.appbar.AppBarLayout>
    
    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recycler_view_designs"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        app:layout_behavior="@string/appbar_scrolling_view_behavior"/>
        
    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fab_filter"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|end"
        android:layout_margin="16dp"
        app:srcCompat="@drawable/ic_filter"/>
</androidx.coordinatorlayout.widget.CoordinatorLayout>
Backend Operations
Kotlin

// ViewModel: DesignViewModel.kt
class DesignViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: DesignRepository
    val allDesigns: LiveData<List<Design>>
    
    init {
        val designDao = AppDatabase.getDatabase(application).designDao()
        repository = DesignRepository(designDao)
        allDesigns = repository.allDesigns
    }
    
    fun searchDesigns(query: String): LiveData<List<Design>> {
        return repository.searchDesigns(query)
    }
    
    fun filterByCategory(category: String): LiveData<List<Design>> {
        return repository.getDesignsByCategory(category)
    }
}

// Repository: DesignRepository.kt
class DesignRepository(private val designDao: DesignDao) {
    val allDesigns: LiveData<List<Design>> = designDao.getAllDesigns()
    
    fun searchDesigns(query: String): LiveData<List<Design>> {
        return designDao.searchDesigns("%$query%")
    }
    
    fun getDesignsByCategory(category: String): LiveData<List<Design>> {
        return designDao.getDesignsByCategory(category)
    }
}
SCREEN 3: BLUEPRINT & MEASUREMENT VIEW (Workshop Tool)
Purpose
Display detailed design blueprints with precise measurements

UI Components
text

1. Top AppBar
   - Back button
   - Design name (title)
   - Download icon
   - Share icon
   
2. Image Container (Zoomable)
   - Blueprint image (PhotoView library)
   - Pinch-to-zoom enabled
   - Double-tap to zoom
   
3. Measurement Panel (Bottom Sheet)
   - Product dimensions
   - Material specifications
   - Component breakdown
   - Assembly notes
   
4. Action Buttons
   - Download PDF
   - Save to Favorites
   - Start Material Tracking
Technical Implementation
Kotlin

// Activity: BlueprintViewActivity.kt
class BlueprintViewActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBlueprintViewBinding
    private lateinit var viewModel: BlueprintViewModel
    private var currentDesign: Design? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBlueprintViewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        val designId = intent.getIntExtra("DESIGN_ID", -1)
        
        setupZoomableImage()
        loadBlueprintData(designId)
        setupActionButtons()
    }
    
    private fun setupZoomableImage() {
        binding.photoViewBlueprint.apply {
            maximumScale = 5.0f
            mediumScale = 2.5f
            minimumScale = 1.0f
        }
    }
    
    private fun loadBlueprintData(designId: Int) {
        viewModel.getDesignById(designId).observe(this) { design ->
            currentDesign = design
            
            // Load blueprint image
            Glide.with(this)
                .load(design.blueprintImageUrl)
                .into(binding.photoViewBlueprint)
            
            // Populate measurements
            binding.apply {
                textViewDimensions.text = design.dimensions
                textViewMaterials.text = design.materialSpecs
                textViewComponents.text = design.componentBreakdown
                textViewNotes.text = design.assemblyNotes
            }
        }
    }
    
    private fun setupActionButtons() {
        binding.buttonDownloadPdf.setOnClickListener {
            generateAndDownloadPDF()
        }
        
        binding.buttonSaveFavorite.setOnClickListener {
            saveBlueprintToFavorites()
        }
        
        binding.buttonStartTracking.setOnClickListener {
            navigateToMaterialTracker()
        }
    }
    
    private fun generateAndDownloadPDF() {
        currentDesign?.let { design ->
            CoroutineScope(Dispatchers.IO).launch {
                val pdfGenerator = BlueprintPDFGenerator(this@BlueprintViewActivity)
                val pdfFile = pdfGenerator.generatePDF(design)
                
                withContext(Dispatchers.Main) {
                    if (pdfFile != null) {
                        Toast.makeText(
                            this@BlueprintViewActivity,
                            "PDF saved to Downloads",
                            Toast.LENGTH_LONG
                        ).show()
                        
                        // Open PDF
                        openPDFFile(pdfFile)
                    } else {
                        Toast.makeText(
                            this@BlueprintViewActivity,
                            "Error generating PDF",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }
    
    private fun openPDFFile(file: File) {
        val uri = FileProvider.getUriForFile(
            this,
            "${packageName}.provider",
            file
        )
        
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        }
        
        startActivity(intent)
    }
}

// PDF Generator: BlueprintPDFGenerator.kt
class BlueprintPDFGenerator(private val context: Context) {
    
    fun generatePDF(design: Design): File? {
        return try {
            val fileName = "Blueprint_${design.name}_${System.currentTimeMillis()}.pdf"
            val file = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                fileName
            )
            
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            val paint = Paint()
            
            // Draw blueprint image
            val bitmap = loadBitmapFromUrl(design.blueprintImageUrl)
            bitmap?.let {
                val scaledBitmap = Bitmap.createScaledBitmap(it, 500, 500, true)
                canvas.drawBitmap(scaledBitmap, 50f, 50f, paint)
            }
            
            // Draw text information
            paint.textSize = 16f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(design.name, 50f, 580f, paint)
            
            paint.textSize = 12f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("Dimensions: ${design.dimensions}", 50f, 610f, paint)
            canvas.drawText("Materials: ${design.materialSpecs}", 50f, 630f, paint)
            canvas.drawText("Components: ${design.componentBreakdown}", 50f, 650f, paint)
            
            // Add notes
            val notes = design.assemblyNotes.split("\n")
            var yPosition = 680f
            notes.forEach { note ->
                canvas.drawText(note, 50f, yPosition, paint)
                yPosition += 20f
            }
            
            document.finishPage(page)
            document.writeTo(FileOutputStream(file))
            document.close()
            
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    private fun loadBitmapFromUrl(url: String): Bitmap? {
        return try {
            Glide.with(context)
                .asBitmap()
                .load(url)
                .submit()
                .get()
        } catch (e: Exception) {
            null
        }
    }
}
XML Layout
XML

<!-- activity_blueprint_view.xml -->
<androidx.coordinatorlayout.widget.CoordinatorLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent">
    
    <com.google.android.material.appbar.AppBarLayout>
        <com.google.android.material.appbar.MaterialToolbar
            android:id="@+id/toolbar"
            app:navigationIcon="@drawable/ic_arrow_back"
            app:menu="@menu/menu_blueprint_view"/>
    </com.google.android.material.appbar.AppBarLayout>
    
    <com.github.chrisbanes.photoview.PhotoView
        android:id="@+id/photo_view_blueprint"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        app:layout_behavior="@string/appbar_scrolling_view_behavior"/>
    
    <com.google.android.material.bottomsheet.BottomSheetBehavior
        android:id="@+id/bottom_sheet_measurements"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        app:behavior_peekHeight="120dp"
        app:layout_behavior="@string/bottom_sheet_behavior">
        
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="16dp">
            
            <TextView
                android:id="@+id/text_view_dimensions"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Dimensions:"
                android:textStyle="bold"/>
            
            <TextView
                android:id="@+id/text_view_materials"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="Materials:"/>
            
            <TextView
                android:id="@+id/text_view_components"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="Components:"/>
            
            <TextView
                android:id="@+id/text_view_notes"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="Assembly Notes:"/>
            
            <com.google.android.material.button.MaterialButton
                android:id="@+id/button_download_pdf"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:text="Download PDF"
                app:icon="@drawable/ic_download"/>
            
            <com.google.android.material.button.MaterialButton
                android:id="@+id/button_start_tracking"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:text="Track Materials"
                style="@style/Widget.Material3.Button.OutlinedButton"/>
        </LinearLayout>
    </com.google.android.material.bottomsheet.BottomSheetBehavior>
</androidx.coordinatorlayout.widget.CoordinatorLayout>
Backend Operations
Load high-resolution blueprint images
Cache images locally for offline access
Generate PDF with iText/PdfBox library
Save favorite blueprints to SQLite
Track blueprint view analytics
SCREEN 4: MATERIAL TRACKER (Logbook)
Purpose
Log and track bamboo/material usage per production batch

UI Components
text

1. Top AppBar
   - Back button
   - Title: "Material Tracker"
   - Filter icon
   
2. Floating Action Button
   - Icon: Add/Plus
   - Action: Open log entry form
   
3. RecyclerView (List of Entries)
   Each Item Shows:
   - Product name
   - Units produced
   - Bamboo poles used
   - Date logged
   - Edit/Delete icons
   
4. Summary Card (Top)
   - Total bamboo poles used (this month)
   - Total units produced
   - Average efficiency
Technical Implementation
Kotlin

// Activity: MaterialTrackerActivity.kt
class MaterialTrackerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMaterialTrackerBinding
    private lateinit var viewModel: MaterialTrackerViewModel
    private lateinit var adapter: MaterialLogAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMaterialTrackerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupRecyclerView()
        observeMaterialLogs()
        setupFAB()
        displaySummary()
    }
    
    private fun setupRecyclerView() {
        adapter = MaterialLogAdapter(
            onEditClick = { log -> showEditDialog(log) },
            onDeleteClick = { log -> confirmDelete(log) }
        )
        
        binding.recyclerViewLogs.apply {
            layoutManager = LinearLayoutManager(this@MaterialTrackerActivity)
            adapter = this@MaterialTrackerActivity.adapter
            addItemDecoration(DividerItemDecoration(context, DividerItemDecoration.VERTICAL))
        }
    }
    
    private fun observeMaterialLogs() {
        viewModel.allMaterialLogs.observe(this) { logs ->
            adapter.submitList(logs)
        }
    }
    
    private fun setupFAB() {
        binding.fabAddLog.setOnClickListener {
            showAddLogDialog()
        }
    }
    
    private fun showAddLogDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_material_log, null)
        
        AlertDialog.Builder(this)
            .setTitle("Log Material Usage")
            .setView(dialogView)
            .setPositiveButton("Save") { dialog, _ ->
                saveMaterialLog(dialogView)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun saveMaterialLog(view: View) {
        val productName = view.findViewById<TextInputEditText>(R.id.edit_product_name).text.toString()
        val units = view.findViewById<TextInputEditText>(R.id.edit_units).text.toString().toIntOrNull() ?: 0
        val bambooPoles = view.findViewById<TextInputEditText>(R.id.edit_bamboo_poles).text.toString().toIntOrNull() ?: 0
        val date = System.currentTimeMillis()
        
        if (productName.isNotEmpty() && units > 0 && bambooPoles > 0) {
            val log = MaterialLog(
                productName = productName,
                unitsProduced = units,
                bambooPoles = bambooPoles,
                dateLogged = date
            )
            
            viewModel.insertLog(log)
            Toast.makeText(this, "Log saved successfully", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun displaySummary() {
        viewModel.getMonthlyStats().observe(this) { stats ->
            binding.apply {
                textTotalPoles.text = "Total Poles: ${stats.totalBambooPoles}"
                textTotalUnits.text = "Total Units: ${stats.totalUnits}"
                textAvgEfficiency.text = String.format("Efficiency: %.2f poles/unit", stats.averageEfficiency)
            }
        }
    }
}

// ViewModel: MaterialTrackerViewModel.kt
class MaterialTrackerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MaterialLogRepository
    val allMaterialLogs: LiveData<List<MaterialLog>>
    
    init {
        val dao = AppDatabase.getDatabase(application).materialLogDao()
        repository = MaterialLogRepository(dao)
        allMaterialLogs = repository.allLogs
    }
    
    fun insertLog(log: MaterialLog) = viewModelScope.launch {
        repository.insert(log)
    }
    
    fun updateLog(log: MaterialLog) = viewModelScope.launch {
        repository.update(log)
    }
    
    fun deleteLog(log: MaterialLog) = viewModelScope.launch {
        repository.delete(log)
    }
    
    fun getMonthlyStats(): LiveData<MaterialStats> {
        return repository.getMonthlyStats()
    }
}

// Adapter: MaterialLogAdapter.kt
class MaterialLogAdapter(
    private val onEditClick: (MaterialLog) -> Unit,
    private val onDeleteClick: (MaterialLog) -> Unit
) : ListAdapter<MaterialLog, MaterialLogAdapter.LogViewHolder>(LogDiffCallback()) {
    
    inner class LogViewHolder(private val binding: ItemMaterialLogBinding) 
        : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(log: MaterialLog) {
            binding.apply {
                textProductName.text = log.productName
                textUnits.text = "Units: ${log.unitsProduced}"
                textBambooPoles.text = "Poles: ${log.bambooPoles}"
                textDate.text = formatDate(log.dateLogged)
                
                buttonEdit.setOnClickListener { onEditClick(log) }
                buttonDelete.setOnClickListener { onDeleteClick(log) }
            }
        }
        
        private fun formatDate(timestamp: Long): String {
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemMaterialLogBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LogViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class LogDiffCallback : DiffUtil.ItemCallback<MaterialLog>() {
        override fun areItemsTheSame(oldItem: MaterialLog, newItem: MaterialLog) = 
            oldItem.id == newItem.id
        
        override fun areContentsTheSame(oldItem: MaterialLog, newItem: MaterialLog) = 
            oldItem == newItem
    }
}
XML Layout
XML

<!-- activity_material_tracker.xml -->
<androidx.coordinatorlayout.widget.CoordinatorLayout>
    
    <com.google.android.material.appbar.AppBarLayout>
        <com.google.android.material.appbar.MaterialToolbar
            android:id="@+id/toolbar"
            app:title="Material Tracker"
            app:navigationIcon="@drawable/ic_arrow_back"/>
    </com.google.android.material.appbar.AppBarLayout>
    
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical"
        app:layout_behavior="@string/appbar_scrolling_view_behavior">
        
        <com.google.android.material.card.MaterialCardView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_margin="16dp">
            
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="16dp">
                
                <TextView
                    android:text="This Month Summary"
                    android:textStyle="bold"
                    android:textSize="16sp"/>
                
                <TextView
                    android:id="@+id/text_total_poles"
                    android:layout_marginTop="8dp"/>
                
                <TextView
                    android:id="@+id/text_total_units"
                    android:layout_marginTop="4dp"/>
                
                <TextView
                    android:id="@+id/text_avg_efficiency"
                    android:layout_marginTop="4dp"/>
            </LinearLayout>
        </com.google.android.material.card.MaterialCardView>
        
        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/recycler_view_logs"
            android:layout_width="match_parent"
            android:layout_height="match_parent"/>
    </LinearLayout>
    
    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fab_add_log"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom|end"
        android:layout_margin="16dp"
        app:srcCompat="@drawable/ic_add"/>
</androidx.coordinatorlayout.widget.CoordinatorLayout>
Backend Operations
Store material logs in SQLite
Calculate monthly/yearly statistics
Generate efficiency reports
Export logs as CSV (optional)
SCREEN 5: PRICE SUGGESTER (Business Logic Calculator)
Purpose
Calculate suggested selling price based on material costs and labor

UI Components
text

1. Input Section
   - Material Cost Per Unit (TextInput with currency)
   - Labor Hours (NumberPicker)
   - Labor Rate Per Hour (TextInput)
   - Profit Margin Percentage (Slider: 20%-100%)
   
2. Calculation Display
   - Material Cost Breakdown
   - Labor Cost Breakdown
   - Profit Amount
   - **Suggested Selling Price** (Large, Bold)
   
3. Action Buttons
   - Recalculate
   - Save Price
   - Adjust Manually
Technical Implementation
Kotlin

// Activity: PriceCalculatorActivity.kt
class PriceCalculatorActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPriceCalculatorBinding
    private var profitMargin = 50 // Default 50%
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPriceCalculatorBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupInputListeners()
        setupProfitMarginSlider()
        setupActionButtons()
    }
    
    private fun setupInputListeners() {
        binding.apply {
            editMaterialCost.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    calculatePrice()
                }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
            
            editLaborHours.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    calculatePrice()
                }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
            
            editLaborRate.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    calculatePrice()
                }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
        }
    }
    
    private fun setupProfitMarginSlider() {
        binding.sliderProfitMargin.apply {
            valueFrom = 20f
            valueTo = 100f
            value = 50f
            stepSize = 5f
            
            addOnChangeListener { slider, value, fromUser ->
                profitMargin = value.toInt()
                binding.textProfitMarginValue.text = "${profitMargin}%"
                calculatePrice()
            }
        }
    }
    
    private fun calculatePrice() {
        val materialCost = binding.editMaterialCost.text.toString().toDoubleOrNull() ?: 0.0
        val laborHours = binding.editLaborHours.text.toString().toDoubleOrNull() ?: 0.0
        val laborRate = binding.editLaborRate.text.toString().toDoubleOrNull() ?: 0.0
        
        val laborCost = laborHours * laborRate
        val totalCost = materialCost + laborCost
        val profitAmount = totalCost * (profitMargin / 100.0)
        val suggestedPrice = totalCost + profitAmount
        
        displayResults(materialCost, laborCost, profitAmount, suggestedPrice)
    }
    
    private fun displayResults(
        materialCost: Double,
        laborCost: Double,
        profitAmount: Double,
        suggestedPrice: Double
    ) {
        binding.apply {
            textMaterialCostResult.text = String.format("Material: ₹%.2f", materialCost)
            textLaborCostResult.text = String.format("Labor: ₹%.2f", laborCost)
            textProfitAmountResult.text = String.format("Profit: ₹%.2f", profitAmount)
            textSuggestedPrice.text = String.format("₹%.2f", suggestedPrice)
        }
    }
    
    private fun setupActionButtons() {
        binding.buttonSavePrice.setOnClickListener {
            // Save calculation to database or SharedPreferences
            savePriceCalculation()
        }
        
        binding.buttonAdjustManually.setOnClickListener {
            showManualAdjustmentDialog()
        }
    }
    
    private fun savePriceCalculation() {
        // Implementation to save price calculation
        Toast.makeText(this, "Price calculation saved", Toast.LENGTH_SHORT).show()
    }
    
    private fun showManualAdjustmentDialog() {
        val currentPrice = binding.textSuggestedPrice.text.toString()
            .replace("₹", "").toDoubleOrNull() ?: 0.0
        
        val dialogView = layoutInflater.inflate(R.layout.dialog_manual_price, null)
        val editManualPrice = dialogView.findViewById<TextInputEditText>(R.id.edit_manual_price)
        editManualPrice.setText(currentPrice.toString())
        
        AlertDialog.Builder(this)
            .setTitle("Adjust Price Manually")
            .setView(dialogView)
            .setPositiveButton("Apply") { dialog, _ ->
                val newPrice = editManualPrice.text.toString().toDoubleOrNull() ?: currentPrice
                binding.textSuggestedPrice.text = String.format("₹%.2f", newPrice)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
XML Layout
XML

<!-- activity_price_calculator.xml -->
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent">
    
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">
        
        <com.google.android.material.card.MaterialCardView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginBottom="16dp">
            
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="16dp">
                
                <TextView
                    android:text="Input Details"
                    android:textStyle="bold"
                    android:textSize="18sp"/>
                
                <com.google.android.material.textfield.TextInputLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:hint="Material Cost Per Unit (₹)">
                    
                    <com.google.android.material.textfield.TextInputEditText
                        android:id="@+id/edit_material_cost"
                        android:inputType="numberDecimal"/>
                </com.google.android.material.textfield.TextInputLayout>
                
                <com.google.android.material.textfield.TextInputLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:hint="Labor Hours">
                    
                    <com.google.android.material.textfield.TextInputEditText
                        android:id="@+id/edit_labor_hours"
                        android:inputType="numberDecimal"/>
                </com.google.android.material.textfield.TextInputLayout>
                
                <com.google.android.material.textfield.TextInputLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="8dp"
                    android:hint="Labor Rate Per Hour (₹)">
                    
                    <com.google.android.material.textfield.TextInputEditText
                        android:id="@+id/edit_labor_rate"
                        android:inputType="numberDecimal"/>
                </com.google.android.material.textfield.TextInputLayout>
                
                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:text="Profit Margin"/>
                
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal">
                    
                    <com.google.android.material.slider.Slider
                        android:id="@+id/slider_profit_margin"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"/>
                    
                    <TextView
                        android:id="@+id/text_profit_margin_value"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="50%"
                        android:textStyle="bold"/>
                </LinearLayout>
            </LinearLayout>
        </com.google.android.material.card.MaterialCardView>
        
        <com.google.android.material.card.MaterialCardView
            android:layout_width="match_parent"
            android:layout_height="wrap_content">
            
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:padding="16dp">
                
                <TextView
                    android:text="Price Breakdown"
                    android:textStyle="bold"
                    android:textSize="18sp"/>
                
                <TextView
                    android:id="@+id/text_material_cost_result"
                    android:layout_marginTop="12dp"
                    android:text="Material: ₹0.00"/>
                
                <TextView
                    android:id="@+id/text_labor_cost_result"
                    android:layout_marginTop="4dp"
                    android:text="Labor: ₹0.00"/>
                
                <TextView
                    android:id="@+id/text_profit_amount_result"
                    android:layout_marginTop="4dp"
                    android:text="Profit: ₹0.00"/>
                
                <View
                    android:layout_width="match_parent"
                    android:layout_height="1dp"
                    android:layout_marginTop="12dp"
                    android:layout_marginBottom="12dp"
                    android:background="?attr/colorOutline"/>
                
                <TextView
                    android:text="Suggested Selling Price"
                    android:textSize="14sp"/>
                
                <TextView
                    android:id="@+id/text_suggested_price"
                    android:layout_marginTop="4dp"
                    android:text="₹0.00"
                    android:textSize="32sp"
                    android:textStyle="bold"
                    android:textColor="?attr/colorPrimary"/>
            </LinearLayout>
        </com.google.android.material.card.MaterialCardView>
        
        <com.google.android.material.button.MaterialButton
            android:id="@+id/button_save_price"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="16dp"
            android:text="Save Calculation"/>
        
        <com.google.android.material.button.MaterialButton
            android:id="@+id/button_adjust_manually"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="Adjust Manually"
            style="@style/Widget.Material3.Button.OutlinedButton"/>
    </LinearLayout>
</ScrollView>
Backend Operations
Real-time price calculation
Save pricing history to database
Track profit margins over time
Generate pricing reports
SCREEN 6: SIMULATED MARKETPLACE (Product Listing)
Purpose
Display finished products available for sale (simulated marketplace)

UI Components
text

1. Top AppBar
   - Search icon
   - Filter icon
   - Title: "Marketplace"
   
2. Filter Chips
   - All Products
   - Furniture
   - Decor
   - Utility
   - Price Range
   
3. RecyclerView (Grid - 2 columns)
   Each Product Card:
   - Product image
   - Product name
   - Price (bold, large)
   - Artisan name
   - Rating (stars)
   - "Contact Seller" button
   
4. Bottom Navigation (Optional)
   - Browse
   - My Listings
   - Messages
Technical Implementation
Kotlin

// Activity: MarketplaceActivity.kt
class MarketplaceActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMarketplaceBinding
    private lateinit var viewModel: MarketplaceViewModel
    private lateinit var productAdapter: MarketplaceProductAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMarketplaceBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupRecyclerView()
        setupFilters()
        observeProducts()
        loadSimulatedProducts()
    }
    
    private fun setupRecyclerView() {
        productAdapter = MarketplaceProductAdapter { product ->
            showProductDetails(product)
        }
        
        binding.recyclerViewMarketplace.apply {
            layoutManager = GridLayoutManager(this@MarketplaceActivity, 2)
            adapter = productAdapter
        }
    }
    
    private fun setupFilters() {
        binding.chipGroupFilters.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val selectedChipId = checkedIds[0]
                val selectedChip = findViewById<Chip>(selectedChipId)
                filterProducts(selectedChip.text.toString())
            }
        }
    }
    
    private fun observeProducts() {
        viewModel.allProducts.observe(this) { products ->
            productAdapter.submitList(products)
        }
    }
    
    private fun loadSimulatedProducts() {
        // Load pre-populated marketplace products
        viewModel.loadSimulatedProducts()
    }
    
    private fun filterProducts(category: String) {
        when (category) {
            "All Products" -> viewModel.allProducts.observe(this) { 
                productAdapter.submitList(it) 
            }
            else -> viewModel.getProductsByCategory(category).observe(this) {
                productAdapter.submitList(it)
            }
        }
    }
    
    private fun showProductDetails(product: MarketplaceProduct) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_product_details, null)
        
        dialogView.findViewById<ImageView>(R.id.image_product).apply {
            Glide.with(this@MarketplaceActivity)
                .load(product.imageUrl)
                .into(this)
        }
        
        dialogView.findViewById<TextView>(R.id.text_product_name).text = product.name
        dialogView.findViewById<TextView>(R.id.text_price).text = "₹${product.price}"
        dialogView.findViewById<TextView>(R.id.text_description).text = product.description
        dialogView.findViewById<TextView>(R.id.text_artisan_name).text = "By: ${product.artisanName}"
        
        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Contact Seller") { dialog, _ ->
                contactSeller(product)
                dialog.dismiss()
            }
            .setNegativeButton("Close", null)
            .show()
    }
    
    private fun contactSeller(product: MarketplaceProduct) {
        // Simulated contact action
        val phoneNumber = product.artisanPhone
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phoneNumber")
        }
        startActivity(intent)
    }
}

// ViewModel: MarketplaceViewModel.kt
class MarketplaceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: MarketplaceRepository
    val allProducts: LiveData<List<MarketplaceProduct>>
    
    init {
        val dao = AppDatabase.getDatabase(application).marketplaceDao()
        repository = MarketplaceRepository(dao)
        allProducts = repository.allProducts
    }
    
    fun loadSimulatedProducts() = viewModelScope.launch {
        val simulatedProducts = listOf(
            MarketplaceProduct(
                name = "Modern Bamboo Planter",
                price = 800.0,
                category = "Decor",
                description = "Elegant bamboo planter with modern geometric design",
                imageUrl = "https://example.com/planter.jpg",
                artisanName = "Ramesh Kumar",
                artisanPhone = "+91-9876543210",
                rating = 4.5f
            ),
            MarketplaceProduct(
                name = "Cane Laptop Stand",
                price = 1200.0,
                category = "Utility",
                description = "Eco-friendly laptop stand with adjustable height",
                imageUrl = "https://example.com/laptop-stand.jpg",
                artisanName = "Priya Devi",
                artisanPhone = "+91-9876543211",
                rating = 4.8f
            ),
            // Add more products...
        )
        
        repository.insertAll(simulatedProducts)
    }
    
    fun getProductsByCategory(category: String): LiveData<List<MarketplaceProduct>> {
        return repository.getProductsByCategory(category)
    }
}

// Adapter: MarketplaceProductAdapter.kt
class MarketplaceProductAdapter(
    private val onProductClick: (MarketplaceProduct) -> Unit
) : ListAdapter<MarketplaceProduct, MarketplaceProductAdapter.ProductViewHolder>(ProductDiffCallback()) {
    
    inner class ProductViewHolder(private val binding: ItemMarketplaceProductBinding) 
        : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(product: MarketplaceProduct) {
            binding.apply {
                textProductName.text = product.name
                textPrice.text = "₹${product.price}"
                textArtisanName.text = product.artisanName
                ratingBar.rating = product.rating
                
                Glide.with(itemView.context)
                    .load(product.imageUrl)
                    .placeholder(R.drawable.placeholder_product)
                    .into(imageViewProduct)
                
                root.setOnClickListener { onProductClick(product) }
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemMarketplaceProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProductViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class ProductDiffCallback : DiffUtil.ItemCallback<MarketplaceProduct>() {
        override fun areItemsTheSame(oldItem: MarketplaceProduct, newItem: MarketplaceProduct) = 
            oldItem.id == newItem.id
        
        override fun areContentsTheSame(oldItem: MarketplaceProduct, newItem: MarketplaceProduct) = 
            oldItem == newItem
    }
}
XML Layout
XML

<!-- activity_marketplace.xml -->
<androidx.coordinatorlayout.widget.CoordinatorLayout>
    
    <com.google.android.material.appbar.AppBarLayout>
        <com.google.android.material.appbar.MaterialToolbar
            android:id="@+id/toolbar"
            app:title="Marketplace"
            app:menu="@menu/menu_marketplace"/>
        
        <com.google.android.material.chip.ChipGroup
            android:id="@+id/chip_group_filters"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:padding="8dp"
            app:singleSelection="true">
            
            <com.google.android.material.chip.Chip
                android:id="@+id/chip_all"
                android:text="All Products"
                android:checked="true"/>
            
            <com.google.android.material.chip.Chip
                android:id="@+id/chip_furniture"
                android:text="Furniture"/>
            
            <com.google.android.material.chip.Chip
                android:id="@+id/chip_decor"
                android:text="Decor"/>
            
            <com.google.android.material.chip.Chip
                android:id="@+id/chip_utility"
                android:text="Utility"/>
        </com.google.android.material.chip.ChipGroup>
    </com.google.android.material.appbar.AppBarLayout>
    
    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/recycler_view_marketplace"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:padding="8dp"
        app:layout_behavior="@string/appbar_scrolling_view_behavior"/>
</androidx.coordinatorlayout.widget.CoordinatorLayout>
3. SCREEN NAVIGATION FLOW & ARCHITECTURE
3.1 Navigation Graph
text

Splash Screen (0)
    ↓
Home/Dashboard (1)
    ├── Browse Designs → Design Feed (2)
    │       ↓
    │   Blueprint View (3)
    │       ↓
    │   Material Tracker (4) / Price Calculator (5)
    │
    ├── View Blueprints → Blueprint List → Blueprint View (3)
    │
    ├── Track Materials → Material Tracker (4)
    │
    ├── Price Calculator → Price Calculator (5)
    │
    └── Marketplace → Marketplace (6)
            ↓
        Product Details Dialog
3.2 Screen Transition Matrix
From Screen	To Screen	Transition Type	Data Passed
Splash	Home	Replace	None
Home	Design Feed	Start	None
Design Feed	Blueprint View	Start	design_id
Blueprint View	Material Tracker	Start	product_name
Blueprint View	Price Calculator	Start	design_data
Home	Material Tracker	Start	None
Home	Price Calculator	Start	None
Home	Marketplace	Start	None
Marketplace	Product Details	Dialog	product_id
3.3 Back Navigation Rules
Kotlin

// In each activity
override fun onBackPressed() {
    when (this) {
        is HomeActivity -> {
            // Show exit confirmation
            showExitDialog()
        }
        else -> {
            // Normal back navigation
            super.onBackPressed()
        }
    }
}
4. FRONTEND DEVELOPMENT GUIDELINES
4.1 Technology Stack
Option 1: Native Android (Kotlin)

text

Language: Kotlin
Min SDK: Android 8.0 (API 26)
Target SDK: Android 13 (API 33)
UI Framework: Material Design 3
Architecture: MVVM (Model-View-ViewModel)
Option 2: Flutter (Cross-platform)

text

Language: Dart
Flutter SDK: 3.x
Material Design: material.dart
State Management: Provider / BLoC
4.2 UI/UX Design Standards
Color Palette (Material Design 3)
XML

<!-- res/values/colors.xml -->
<resources>
    <!-- Primary Colors -->
    <color name="primary">#6B4226</color> <!-- Bamboo Brown -->
    <color name="primary_light">#A67C5E</color>
    <color name="primary_dark">#4A2C1A</color>
    
    <!-- Secondary Colors -->
    <color name="secondary">#8BC34A</color> <!-- Eco Green -->
    <color name="secondary_light">#BFEF7D</color>
    <color name="secondary_dark">#5A9216</color>
    
    <!-- Background Colors -->
    <color name="background">#F5F5F5</color>
    <color name="surface">#FFFFFF</color>
    
    <!-- Text Colors -->
    <color name="text_primary">#212121</color>
    <color name="text_secondary">#757575</color>
</resources>
Typography
XML

<!-- res/values/themes.xml -->
<style name="TextAppearance.App.Headline1" parent="TextAppearance.Material3.HeadlineLarge">
    <item name="android:textSize">32sp</item>
    <item name="android:textStyle">bold</item>
</style>

<style name="TextAppearance.App.Body1" parent="TextAppearance.Material3.BodyLarge">
    <item name="android:textSize">16sp</item>
</style>

<style name="TextAppearance.App.Button" parent="TextAppearance.Material3.LabelLarge">
    <item name="android:textSize">14sp</item>
    <item name="android:textStyle">bold</item>
</style>
Component Styling
XML

<!-- Dashboard Card Style -->
<style name="DashboardCard">
    <item name="cardElevation">4dp</item>
    <item name="cardCornerRadius">12dp</item>
    <item name="android:layout_width">match_parent</item>
    <item name="android:layout_height">120dp</item>
    <item name="android:layout_margin">8dp</item>
</style>

<!-- Material Button Style -->
<style name="PrimaryButton" parent="Widget.Material3.Button">
    <item name="cornerRadius">8dp</item>
    <item name="android:textAllCaps">false</item>
</style>
4.3 Responsive Layout Guidelines
XML

<!-- Use ConstraintLayout for flexibility -->
<androidx.constraintlayout.widget.ConstraintLayout>
    <!-- Percentage-based constraints -->
    <ImageView
        android:id="@+id/image"
        app:layout_constraintWidth_percent="0.4"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"/>
</androidx.constraintlayout.widget.ConstraintLayout>

<!-- Support multiple screen sizes -->
<!-- res/values/dimens.xml -->
<dimen name="card_padding">16dp</dimen>

<!-- res/values-sw600dp/dimens.xml (Tablets) -->
<dimen name="card_padding">24dp</dimen>
4.4 Image Loading & Caching
Kotlin

// Use Glide for efficient image loading
dependencies {
    implementation 'com.github.bumptech.glide:glide:4.15.1'
}

// Implementation
Glide.with(context)
    .load(imageUrl)
    .placeholder(R.drawable.placeholder)
    .error(R.drawable.error_image)
    .diskCacheStrategy(DiskCacheStrategy.ALL)
    .into(imageView)
5. BACKEND DEVELOPMENT GUIDELINES
5.1 Database Architecture (SQLite)
Database Schema
Kotlin

// Database: AppDatabase.kt
@Database(
    entities = [
        Design::class,
        MaterialLog::class,
        MarketplaceProduct::class,
        UserPreference::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun designDao(): DesignDao
    abstract fun materialLogDao(): MaterialLogDao
    abstract fun marketplaceDao(): MarketplaceDao
    abstract fun userPreferenceDao(): UserPreferenceDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hasta_shilpa_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
Entity Models
Kotlin

// Entity: Design.kt
@Entity(tableName = "designs")
data class Design(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    
    @ColumnInfo(name = "name")
    val name: String,
    
    @ColumnInfo(name = "category")
    val category: String,
    
    @ColumnInfo(name = "description")
    val description: String,
    
    @ColumnInfo(name = "image_url")
    val imageUrl: String,
    
    @ColumnInfo(name = "blueprint_image_url")
    val blueprintImageUrl: String,
    
    @ColumnInfo(name = "dimensions")
    val dimensions: String,
    
    @ColumnInfo(name = "material_specs")
    val materialSpecs: String,
    
    @ColumnInfo(name = "component_breakdown")
    val componentBreakdown: String,
    
    @ColumnInfo(name = "assembly_notes")
    val assemblyNotes: String,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)

// Entity: MaterialLog.kt
@Entity(tableName = "material_logs")
data class MaterialLog(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    
    @ColumnInfo(name = "product_name")
    val productName: String,
    
    @ColumnInfo(name = "units_produced")
    val unitsProduced: Int,
    
    @ColumnInfo(name = "bamboo_poles")
    val bambooPoles: Int,
    
    @ColumnInfo(name = "date_logged")
    val dateLogged: Long = System.currentTimeMillis()
)

// Entity: MarketplaceProduct.kt
@Entity(tableName = "marketplace_products")
data class MarketplaceProduct(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    
    @ColumnInfo(name = "name")
    val name: String,
    
    @ColumnInfo(name = "price")
    val price: Double,
    
    @ColumnInfo(name = "category")
    val category: String,
    
    @ColumnInfo(name = "description")
    val description: String,
    
    @ColumnInfo(name = "image_url")
    val imageUrl: String,
    
    @ColumnInfo(name = "artisan_name")
    val artisanName: String,
    
    @ColumnInfo(name = "artisan_phone")
    val artisanPhone: String,
    
    @ColumnInfo(name = "rating")
    val rating: Float
)
DAO (Data Access Objects)
Kotlin

// DAO: DesignDao.kt
@Dao
interface DesignDao {
    @Query("SELECT * FROM designs ORDER BY created_at DESC")
    fun getAllDesigns(): LiveData<List<Design>>
    
    @Query("SELECT * FROM designs WHERE id = :designId")
    fun getDesignById(designId: Int): LiveData<Design>
    
    @Query("SELECT * FROM designs WHERE category = :category")
    fun getDesignsByCategory(category: String): LiveData<List<Design>>
    
    @Query("SELECT * FROM designs WHERE name LIKE :searchQuery")
    fun searchDesigns(searchQuery: String): LiveData<List<Design>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(design: Design)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(designs: List<Design>)
    
    @Update
    suspend fun update(design: Design)
    
    @Delete
    suspend fun delete(design: Design)
}

// DAO: MaterialLogDao.kt
@Dao
interface MaterialLogDao {
    @Query("SELECT * FROM material_logs ORDER BY date_logged DESC")
    fun getAllLogs(): LiveData<List<MaterialLog>>
    
    @Query("SELECT * FROM material_logs WHERE date_logged >= :startDate")
    fun getLogsSince(startDate: Long): LiveData<List<MaterialLog>>
    
    @Query("""
        SELECT 
            SUM(bamboo_poles) as totalBambooPoles,
            SUM(units_produced) as totalUnits,
            CAST(SUM(bamboo_poles) AS FLOAT) / SUM(units_produced) as averageEfficiency
        FROM material_logs
        WHERE date_logged >= :startOfMonth
    """)
    fun getMonthlyStats(startOfMonth: Long): LiveData<MaterialStats>
    
    @Insert
    suspend fun insert(log: MaterialLog)
    
    @Update
    suspend fun update(log: MaterialLog)
    
    @Delete
    suspend fun delete(log: MaterialLog)
}

// Data class for stats
data class MaterialStats(
    val totalBambooPoles: Int,
    val totalUnits: Int,
    val averageEfficiency: Float
)
5.2 Repository Pattern
Kotlin

// Repository: DesignRepository.kt
class DesignRepository(private val designDao: DesignDao) {
    val allDesigns: LiveData<List<Design>> = designDao.getAllDesigns()
    
    suspend fun insert(design: Design) {
        designDao.insert(design)
    }
    
    suspend fun insertAll(designs: List<Design>) {
        designDao.insertAll(designs)
    }
    
    fun searchDesigns(query: String): LiveData<List<Design>> {
        return designDao.searchDesigns(query)
    }
    
    fun getDesignsByCategory(category: String): LiveData<List<Design>> {
        return designDao.getDesignsByCategory(category)
    }
    
    fun getDesignById(id: Int): LiveData<Design> {
        return designDao.getDesignById(id)
    }
}
5.3 Data Seeding (Initial Content)
Kotlin

// Seed data on first app launch
class DataSeeder(private val database: AppDatabase) {
    
    suspend fun seedInitialData() {
        val designDao = database.designDao()
        
        val initialDesigns = listOf(
            Design(
                name = "Bamboo Laptop Stand",
                category = "Utility",
                description = "Modern bamboo laptop stand with ergonomic design",
                imageUrl = "file:///android_asset/designs/laptop_stand.jpg",
                blueprintImageUrl = "file:///android_asset/blueprints/laptop_stand_blueprint.png",
                dimensions = "Height: 15cm, Width: 30cm, Depth: 20cm",
                materialSpecs = "Bamboo poles (2cm diameter): 4 pieces, Screws: 8 pieces",
                componentBreakdown = "Base: 2 poles, Stand: 2 poles, Support bars: 4 pieces",
                assemblyNotes = "1. Cut poles to specified lengths\n2. Sand all edges smooth\n3. Drill holes for screws\n4. Assemble base first\n5. Attach stand at 20° angle"
            ),
            Design(
                name = "Modern Lamp Shade",
                category = "Decor",
                description = "Geometric bamboo lamp shade with warm lighting",
                imageUrl = "file:///android_asset/designs/lamp_shade.jpg",
                blueprintImageUrl = "file:///android_asset/blueprints/lamp_shade_blueprint.png",
                dimensions = "Height: 25cm, Diameter: 20cm",
                materialSpecs = "Thin bamboo strips: 50 pieces (40cm each), Binding wire: 5 meters",
                componentBreakdown = "Circular frame: 2 rings, Vertical strips: 20 pieces, Horizontal strips: 30 pieces",
                assemblyNotes = "1. Create two circular frames\n2. Connect frames with vertical strips\n3. Weave horizontal strips\n4. Bind all joints with wire\n5. Apply natural finish"
            ),
            // Add 10-15 more designs...
        )
        
        designDao.insertAll(initialDesigns)
    }
}
5.4 Local File Storage
Kotlin

// Store images and PDFs locally
class FileStorageManager(private val context: Context) {
    
    fun saveBlueprint(design: Design, bitmap: Bitmap): File {
        val fileName = "blueprint_${design.id}_${System.currentTimeMillis()}.png"
        val file = File(context.filesDir, "blueprints/$fileName")
        
        file.parentFile?.mkdirs()
        
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        
        return file
    }
    
    fun savePDF(pdfFile: File): File {
        val downloadDir = Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_DOWNLOADS
        )
        val destFile = File(downloadDir, pdfFile.name)
        
        pdfFile.copyTo(destFile, overwrite = true)
        
        return destFile
    }
}
6. DATABASE SCHEMA & DATA MODELS
6.1 Complete Entity Relationship Diagram
text

┌─────────────────┐
│    DESIGNS      │
├─────────────────┤
│ id (PK)         │
│ name            │
│ category        │
│ description     │
│ image_url       │
│ blueprint_url   │
│ dimensions      │
│ material_specs  │
│ components      │
│ assembly_notes  │
│ created_at      │
└─────────────────┘

┌─────────────────┐
│ MATERIAL_LOGS   │
├─────────────────┤
│ id (PK)         │
│ product_name    │
│ units_produced  │
│ bamboo_poles    │
│ date_logged     │
└─────────────────┘

┌──────────────────────┐
│ MARKETPLACE_PRODUCTS │
├──────────────────────┤
│ id (PK)              │
│ name                 │
│ price                │
│ category             │
│ description          │
│ image_url            │
│ artisan_name         │
│ artisan_phone        │
│ rating               │
└──────────────────────┘

┌──────────────────┐
│ USER_PREFERENCES │
├──────────────────┤
│ id (PK)          │
│ key              │
│ value            │
│ updated_at       │
└──────────────────┘
6.2 Sample Data
Kotlin

// Sample Design Entry
val sampleDesign = Design(
    id = 1,
    name = "Bamboo Organizer Desk",
    category = "Furniture",
    description = "Multi-compartment desk organizer with modern minimalist design",
    imageUrl = "file:///android_asset/designs/desk_organizer.jpg",
    blueprintImageUrl = "file:///android_asset/blueprints/desk_organizer_blueprint.png",
    dimensions = "Length: 40cm, Width: 15cm, Height: 12cm",
    materialSpecs = "Bamboo plywood (5mm): 2 sheets, Bamboo poles (1cm): 6 pieces, Wood glue: 100ml",
    componentBreakdown = "Base panel, 4 dividers, 2 side panels, 1 back panel",
    assemblyNotes = "1. Cut all panels to size using blueprint\n2. Sand edges smooth\n3. Apply wood glue to joints\n4. Assemble dividers first\n5. Attach side and back panels\n6. Let dry for 24 hours\n7. Apply natural varnish",
    createdAt = System.currentTimeMillis()
)

// Sample Material Log Entry
val sampleLog = MaterialLog(
    id = 1,
    productName = "Bamboo Laptop Stand",
    unitsProduced = 5,
    bambooPoles = 20,
    dateLogged = System.currentTimeMillis()
)

// Sample Marketplace Product
val sampleProduct = MarketplaceProduct(
    id = 1,
    name = "Handwoven Cane Chair",
    price = 3500.0,
    category = "Furniture",
    description = "Traditional craftsmanship meets modern design in this comfortable cane chair",
    imageUrl = "file:///android_asset/marketplace/cane_chair.jpg",
    artisanName = "Lakshmi Artisans Collective",
    artisanPhone = "+91-9876543210",
    rating = 4.7f
)
7. API & INTEGRATION SPECIFICATIONS
7.1 Optional Firebase Integration (Phase 2)
Kotlin

// Firebase Realtime Database Structure
{
  "designs": {
    "design_id_1": {
      "name": "Bamboo Laptop Stand",
      "category": "Utility",
      "imageUrl": "https://storage.firebase.com/...",
      "blueprintUrl": "https://storage.firebase.com/...",
      // ... other fields
    }
  },
  "marketplace_products": {
    "product_id_1": {
      "name": "Cane Chair",
      "price": 3500,
      // ... other fields
    }
  }
}

// Firebase Storage for images
// Path: /designs/{design_id}/image.jpg
// Path: /designs/{design_id}/blueprint.png
7.2 Offline-First Sync Strategy
Kotlin

class SyncManager(
    private val context: Context,
    private val database: AppDatabase
) {
    
    fun syncDesigns() {
        if (isNetworkAvailable()) {
            // Fetch from Firebase
            // Update local database
            // Cache images
        }
    }
    
    fun syncMarketplaceProducts() {
        if (isNetworkAvailable()) {
            // Fetch latest products
            // Update local cache
        }
    }
    
    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager
        
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        
        return capabilities?.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) == true
    }
}
8. UI/UX DESIGN STANDARDS
8.1 Accessibility Guidelines
XML

<!-- Large text support -->
<TextView
    android:id="@+id/text"
    android:textSize="@dimen/text_size_body"
    android:textColor="?attr/colorOnSurface"
    android:contentDescription="Product name"/>

<!-- High contrast mode -->
<style name="Theme.HastaShilpa.HighContrast">
    <item name="colorPrimary">@color/black</item>
    <item name="colorOnPrimary">@color/white</item>
</style>

<!-- Touch target sizes (minimum 48dp) -->
<ImageButton
    android:minWidth="48dp"
    android:minHeight="48dp"/>
8.2 Error Handling UI
Kotlin

// Display user-friendly error messages
fun showError(message: String, action: (() -> Unit)? = null) {
    Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).apply {
        action?.let {
            setAction("Retry") { it.invoke() }
        }
        show()
    }
}

// Empty state design
<!-- empty_state.xml -->
<LinearLayout
    android:orientation="vertical"
    android:gravity="center">
    
    <ImageView
        android:src="@drawable/ic_empty_box"
        android:tint="?attr/colorOutline"/>
    
    <TextView
        android:text="No designs found"
        android:textSize="18sp"
        android:layout_marginTop="16dp"/>
    
    <TextView
        android:text="Check back later for new designs"
        android:textColor="?attr/colorOnSurfaceVariant"
        android:layout_marginTop="8dp"/>
    
    <Button
        android:text="Refresh"
        android:layout_marginTop="16dp"/>
</LinearLayout>
8.3 Loading States
Kotlin

// Show shimmer effect while loading
dependencies {
    implementation 'com.facebook.shimmer:shimmer:0.5.0'
}

<!-- shimmer_design_card.xml -->
<com.facebook.shimmer.ShimmerFrameLayout
    android:id="@+id/shimmer_layout"
    android:layout_width="match_parent"
    android:layout_height="wrap_content">
    
    <LinearLayout>
        <View
            android:layout_width="match_parent"
            android:layout_height="200dp"
            android:background="@color/shimmer_placeholder"/>
        
        <View
            android:layout_width="150dp"
            android:layout_height="20dp"
            android:layout_marginTop="8dp"
            android:background="@color/shimmer_placeholder"/>
    </LinearLayout>
</com.facebook.shimmer.ShimmerFrameLayout>
9. TESTING & QUALITY ASSURANCE
9.1 Unit Testing
Kotlin

// Test: DesignRepositoryTest.kt
@RunWith(AndroidJUnit4::class)
class DesignRepositoryTest {
    
    private lateinit var database: AppDatabase
    private lateinit var designDao: DesignDao
    private lateinit var repository: DesignRepository
    
    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        designDao = database.designDao()
        repository = DesignRepository(designDao)
    }
    
    @After
    fun tearDown() {
        database.close()
    }
    
    @Test
    fun insertDesign_retrievesDesign() = runBlocking {
        val design = Design(
            name = "Test Design",
            category = "Furniture",
            description = "Test",
            imageUrl = "",
            blueprintImageUrl = "",
            dimensions = "10x10",
            materialSpecs = "Bamboo",
            componentBreakdown = "Parts",
            assemblyNotes = "Steps"
        )
        
        repository.insert(design)
        
        val allDesigns = repository.allDesigns.getOrAwaitValue()
        Assert.assertTrue(allDesigns.contains(design))
    }
}

// Helper extension
fun <T> LiveData<T>.getOrAwaitValue(): T {
    var data: T? = null
    val latch = CountDownLatch(1)
    val observer = object : Observer<T> {
        override fun onChanged(value: T) {
            data = value
            latch.countDown()
            this@getOrAwaitValue.removeObserver(this)
        }
    }
    this.observeForever(observer)
    latch.await(2, TimeUnit.SECONDS)
    return data as T
}
9.2 UI Testing
Kotlin

// Test: DesignFeedActivityTest.kt
@RunWith(AndroidJUnit4::class)
class DesignFeedActivityTest {
    
    @get:Rule
    val activityRule = ActivityScenarioRule(DesignFeedActivity::class.java)
    
    @Test
    fun displayDesigns_showsRecyclerView() {
        onView(withId(R.id.recycler_view_designs))
            .check(matches(isDisplayed()))
    }
    
    @Test
    fun clickDesign_opensBlueprint() {
        onView(withId(R.id.recycler_view_designs))
            .perform(
                RecyclerViewActions.actionOnItemAtPosition<RecyclerView.ViewHolder>(
                    0,
                    click()
                )
            )
        
        onView(withId(R.id.photo_view_blueprint))
            .check(matches(isDisplayed()))
    }
    
    @Test
    fun searchDesigns_filtersResults() {
        onView(withId(R.id.edit_text_search))
            .perform(typeText("Lamp"), closeSoftKeyboard())
        
        onView(withId(R.id.recycler_view_designs))
            .check(matches(hasMinimumChildCount(1)))
    }
}
9.3 Performance Testing
Kotlin

// Measure screen load time
@RunWith(AndroidJUnit4::class)
class PerformanceTest {
    
    @Test
    fun measureDesignFeedLoadTime() {
        val scenario = ActivityScenario.launch(DesignFeedActivity::class.java)
        
        val startTime = System.currentTimeMillis()
        
        onView(withId(R.id.recycler_view_designs))
            .check(matches(isDisplayed()))
        
        val endTime = System.currentTimeMillis()
        val loadTime = endTime - startTime
        
        Assert.assertTrue("Load time should be < 2000ms", loadTime < 2000)
    }
}
9.4 Testing Checklist
text

✓ All screens load without crashes
✓ Navigation flows work correctly
✓ Database operations persist data
✓ PDF generation works
✓ Image loading is smooth
✓ Offline mode functions properly
✓ Search and filters work
✓ Material tracking calculations are accurate
✓ Price calculator shows correct results
✓ Back button behavior is correct
✓ App handles low memory situations
✓ No memory leaks
✓ Responsive on different screen sizes
✓ Accessibility features work
10. DEPLOYMENT CHECKLIST
10.1 Pre-Build Checklist
text

✅ All features implemented
✅ Unit tests passed (80%+ coverage)
✅ UI tests passed
✅ Code reviewed and optimized
✅ ProGuard/R8 enabled
✅ Unused resources removed
✅ App icons generated (all densities)
✅ Screenshots prepared
✅ Privacy policy created
✅ Version number incremented
10.2 Build Configuration
gradle

// app/build.gradle
android {
    compileSdk 33
    
    defaultConfig {
        applicationId "com.hastashilpa.artisan"
        minSdk 26
        targetSdk 33
        versionCode 1
        versionName "1.0.0"
        
        testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"
    }
    
    buildTypes {
        release {
            minifyEnabled true
            shrinkResources true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
            
            // Signing configuration
            signingConfig signingConfigs.release
        }
    }
    
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }
    
    kotlinOptions {
        jvmTarget = '1.8'
    }
    
    buildFeatures {
        viewBinding true
    }
}

dependencies {
    // Core
    implementation 'androidx.core:core-ktx:1.10.1'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.9.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    
    // Lifecycle & ViewModel
    implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1'
    implementation 'androidx.lifecycle:lifecycle-livedata-ktx:2.6.1'
    
    // Room Database
    implementation 'androidx.room:room-runtime:2.5.2'
    implementation 'androidx.room:room-ktx:2.5.2'
    kapt 'androidx.room:room-compiler:2.5.2'
    
    // Coroutines
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1'
    
    // Image Loading
    implementation 'com.github.bumptech.glide:glide:4.15.1'
    kapt 'com.github.bumptech.glide:compiler:4.15.1'
    
    // Zoomable Image
    implementation 'com.github.chrisbanes:PhotoView:2.3.0'
    
    // PDF Generation
    implementation 'com.itextpdf:itext7-core:7.2.5'
    
    // Firebase (Optional)
    implementation platform('com.google.firebase:firebase-bom:32.1.1')
    implementation 'com.google.firebase:firebase-database-ktx'
    implementation 'com.google.firebase:firebase-storage-ktx'
    
    // Testing
    testImplementation 'junit:junit:4.13.2'
    testImplementation 'androidx.arch.core:core-testing:2.2.0'
    androidTestImplementation 'androidx.test.ext:junit:1.1.5'
    androidTestImplementation 'androidx.test.espresso:espresso-core:3.5.1'
}
10.3 ProGuard Rules
proguard

# proguard-rules.pro

# Keep Room entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers class * {
    @androidx.room.* *;
}

# Keep Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class com.bumptech.glide.** { *; }

# Keep iText
-keep class com.itextpdf.** { *; }
-dontwarn com.itextpdf.**
10.4 APK Signing
Bash

# Generate keystore
keytool -genkey -v -keystore hasta_shilpa_release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias hasta_shilpa_key

# Sign APK
jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 \
  -keystore hasta_shilpa_release.jks \
  app-release-unsigned.apk hasta_shilpa_key

# Verify signature
jarsigner -verify -verbose -certs app-release-unsigned.apk
10.5 Play Store Submission
text

Required Assets:
- App icon (512x512 PNG)
- Feature graphic (1024x500 PNG)
- Screenshots (min 2, recommended 8)
  * Phone: 16:9 or 9:16 ratio
  * Tablet: 1920x1080 or 1080x1920
- Short description (80 chars max)
- Full description (4000 chars max)
- Privacy policy URL

Content Rating:
- Select "Utility" category
- Answer content questionnaire
- Target rating: Everyone

Pricing & Distribution:
- Free app
- Available in India
- Target devices: Phones and Tablets
CONCLUSION
This SOP provides a complete guide for developing Hasta-Shilpa from scratch. The development team should follow these specifications exactly to ensure consistency and quality.

Next Steps:

Set up development environment
Create project structure following MVVM architecture
Implement database schema and entities
Build screens one by one following the specifications
Test each feature thoroughly
Integrate all screens with navigation
Perform quality assurance
Build and deploy
Support Resources:

Official Android Documentation: https://developer.android.com
Material Design Guidelines: https://m3.material.io
Room Database Guide: https://developer.android.com/training/data-storage/room
Kotlin Coroutines: https://kotlinlang.org/docs/coroutines-overview.html
