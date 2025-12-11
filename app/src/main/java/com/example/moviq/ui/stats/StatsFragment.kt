package tn.esprit.MOVIQ.ui.stats

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.moviq.ui.stats.StatsPeriod
import com.example.moviq.ui.stats.StatsViewModel
import com.example.moviq.ui.stats.UserStats
import com.example.moviq.ui.stats.ActivityDataItem
import com.example.moviq.ui.stats.GenreDataItem
import com.example.moviq.ui.stats.TopActorItem
import tn.esprit.MOVIQ.R
import tn.esprit.MOVIQ.databinding.FragmentStatsBinding
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class StatsFragment : Fragment() {
    
    private var _binding: FragmentStatsBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: StatsViewModel by viewModels()
    private lateinit var topActorsAdapter: TopActorsAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViews()
        setupObservers()
        setupPeriodSelector()
        
        viewModel.loadStats()
    }
    
    private fun setupViews() {
        // Setup RecyclerView pour top acteurs
        topActorsAdapter = TopActorsAdapter()
        binding.topActorsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = topActorsAdapter
        }
        
        // Animations d'entrée
        animateCardsEntrance()
    }
    
    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.stats.collect { stats ->
                updateStatsCards(stats)
            }
        }
        
        lifecycleScope.launch {
            viewModel.activityData.collect { data ->
                updateActivityChart(data)
            }
        }
        
        lifecycleScope.launch {
            viewModel.genreData.collect { data ->
                updateGenreChart(data)
            }
        }
        
        lifecycleScope.launch {
            viewModel.topActors.collect { actors ->
                topActorsAdapter.submitList(actors)
            }
        }
        
        lifecycleScope.launch {
            viewModel.watchTimeProgress.collect { progress ->
                updateWatchTimeProgress(progress)
            }
        }
    }
    
    private fun setupPeriodSelector() {
        binding.periodChipGroup.setOnCheckedChangeListener { _, checkedId ->
            val period = when (checkedId) {
                R.id.chipWeek -> StatsPeriod.WEEK
                R.id.chipMonth -> StatsPeriod.MONTH
                R.id.chipYear -> StatsPeriod.YEAR
                R.id.chipAllTime -> StatsPeriod.ALL_TIME
                else -> StatsPeriod.WEEK
            }
            viewModel.changePeriod(period)
        }
    }
    
    private fun updateStatsCards(stats: UserStats) {
        // Films vus
        animateCounterText(binding.moviesCountText, 0, stats.moviesWatched)
        binding.moviesTrendText.apply {
            text = "${if (stats.moviesTrend >= 0) "+" else ""}${stats.moviesTrend}%"
            setTextColor(
                ContextCompat.getColor(
                    context,
                    if (stats.moviesTrend >= 0) R.color.green else R.color.red
                )
            )
        }
        
        // Acteurs découverts
        animateCounterText(binding.actorsCountText, 0, stats.actorsDiscovered)
        binding.actorsTrendText.apply {
            text = "${if (stats.actorsTrend >= 0) "+" else ""}${stats.actorsTrend}%"
            setTextColor(
                ContextCompat.getColor(
                    context,
                    if (stats.actorsTrend >= 0) R.color.green else R.color.red
                )
            )
        }
        
        // Temps total
        binding.watchTimeText.text = stats.totalWatchTime
        binding.watchTimeTrendText.apply {
            text = "${if (stats.timeTrend >= 0) "+" else ""}${stats.timeTrend}%"
            setTextColor(
                ContextCompat.getColor(
                    context,
                    if (stats.timeTrend >= 0) R.color.green else R.color.red
                )
            )
        }
        
        // Streak
        animateCounterText(binding.streakCountText, 0, stats.currentStreak)
        binding.streakTrendText.apply {
            text = "${if (stats.streakTrend >= 0) "+" else ""}${stats.streakTrend}%"
            setTextColor(
                ContextCompat.getColor(
                    context,
                    if (stats.streakTrend >= 0) R.color.green else R.color.red
                )
            )
        }
        
        // User level
        binding.userLevelText.text = "${stats.moviesWatched / 10}"
        
        // Watch time details
        binding.hoursThisWeekText.text = "${stats.hoursThisWeek}h"
        binding.averagePerDayText.text = stats.averagePerDay
    }
    
    private fun updateActivityChart(data: List<ActivityDataItem>) {
        val entries = data.mapIndexed { index, item ->
            Entry(index.toFloat(), item.count.toFloat())
        }
        
        val dataSet = LineDataSet(entries, "Films vus").apply {
            color = ContextCompat.getColor(requireContext(), R.color.purple)
            setCircleColor(ContextCompat.getColor(requireContext(), R.color.pink))
            lineWidth = 3f
            circleRadius = 5f
            setDrawCircleHole(false)
            valueTextSize = 10f
            setDrawFilled(true)
            fillColor = ContextCompat.getColor(requireContext(), R.color.purple_light)
            mode = LineDataSet.Mode.CUBIC_BEZIER
            cubicIntensity = 0.2f
        }
        
        val lineData = LineData(dataSet)
        
        binding.activityChart.apply {
            this.data = lineData
            description.isEnabled = false
            legend.isEnabled = false
            
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                valueFormatter = IndexAxisValueFormatter(data.map { it.day })
                setDrawGridLines(false)
                textColor = ContextCompat.getColor(requireContext(), R.color.gray)
            }
            
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = ContextCompat.getColor(requireContext(), R.color.gray_light)
                textColor = ContextCompat.getColor(requireContext(), R.color.gray)
            }
            
            axisRight.isEnabled = false
            
            animateX(1000, Easing.EaseInOutCubic)
            invalidate()
        }
    }
    
    private fun updateGenreChart(data: List<GenreDataItem>) {
        val entries = data.map { PieEntry(it.count.toFloat(), it.name) }
        
        val colors = listOf(
            ContextCompat.getColor(requireContext(), R.color.red),
            ContextCompat.getColor(requireContext(), R.color.orange),
            ContextCompat.getColor(requireContext(), R.color.blue),
            ContextCompat.getColor(requireContext(), R.color.purple),
            ContextCompat.getColor(requireContext(), R.color.pink)
        )
        
        val dataSet = PieDataSet(entries, "").apply {
            this.colors = colors
            sliceSpace = 3f
            selectionShift = 8f
            valueTextSize = 12f
            valueTextColor = ContextCompat.getColor(requireContext(), android.R.color.white)
        }
        
        val pieData = PieData(dataSet)
        
        binding.genreChart.apply {
            this.data = pieData
            description.isEnabled = false
            isRotationEnabled = true
            setDrawEntryLabels(false)
            legend.apply {
                isEnabled = true
                textColor = ContextCompat.getColor(requireContext(), R.color.white)
            }
            setHoleColor(ContextCompat.getColor(requireContext(), android.R.color.transparent))
            holeRadius = 50f
            transparentCircleRadius = 55f
            centerText = "Genres"
            setCenterTextSize(18f)
            setCenterTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            
            animateY(1000, Easing.EaseInOutCubic)
            invalidate()
        }
    }
    
    private fun updateWatchTimeProgress(progress: Double) {
        val progressInt = (progress * 100).toInt()
        
        binding.watchTimeProgressBar.apply {
            max = 100
            val progressBar = this
            ValueAnimator.ofInt(0, progressInt).apply {
                duration = 1000
                interpolator = DecelerateInterpolator()
                addUpdateListener { animation ->
                    progressBar.progress = animation.animatedValue as Int
                }
                start()
            }
        }
        
        binding.watchTimeProgressText.text = "$progressInt%"
    }
    
    private fun animateCounterText(textView: View, start: Int, end: Int) {
        if (textView !is android.widget.TextView) return
        
        ValueAnimator.ofInt(start, end).apply {
            duration = 1000
            interpolator = DecelerateInterpolator()
            addUpdateListener { animation ->
                textView.text = (animation.animatedValue as Int).toString()
            }
            start()
        }
    }
    
    private fun animateCardsEntrance() {
        val cards = listOf(
            binding.moviesCard,
            binding.actorsCard,
            binding.watchTimeCard,
            binding.streakCard
        )
        
        cards.forEachIndexed { index, card ->
            card.apply {
                alpha = 0f
                translationY = 100f
                animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(500)
                    .setStartDelay((index * 100).toLong())
                    .setInterpolator(DecelerateInterpolator())
                    .start()
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// Adapter pour top acteurs
class TopActorsAdapter : RecyclerView.Adapter<TopActorsAdapter.ViewHolder>() {
    
    private var actors = listOf<TopActorItem>()
    
    fun submitList(list: List<TopActorItem>) {
        actors = list
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_top_actor, parent, false)
        return ViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(actors[position])
    }
    
    override fun getItemCount() = actors.size
    
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: android.widget.TextView = itemView.findViewById(R.id.actorNameText)
        private val moviesCountText: android.widget.TextView = itemView.findViewById(R.id.moviesCountText)
        private val rankBadge: android.widget.TextView = itemView.findViewById(R.id.rankBadge)
        private val avatarView: View = itemView.findViewById(R.id.actorAvatar)
        
        fun bind(actor: TopActorItem) {
            nameText.text = actor.name
            moviesCountText.text = "${actor.moviesCount} films"
            rankBadge.text = "#${actor.rank}"
            
            // Animation d'apparition
            itemView.apply {
                alpha = 0f
                scaleX = 0.8f
                scaleY = 0.8f
                animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(300)
                    .setStartDelay((actor.rank * 50).toLong())
                    .start()
            }
        }
    }
}
