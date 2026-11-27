package com.greengauge

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.greengauge.databinding.FragmentDashboardBinding

class DashboardFragment : Fragment(), UniversalAdapterListener {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AppViewModel by activityViewModels()

    private lateinit var recentActivitiesAdapter: UniversalAdapter
    private lateinit var achievementsAdapter: UniversalAdapter
    private lateinit var dailyTipsAdapter: UniversalAdapter

    private var hasPlayedEntranceAnimation = false
    private var badgePulseAnimator: android.animation.ObjectAnimator? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerViews()
        setupChartAppearance()
        setupClickListeners()
        observeViewModel()
        setupChallengeCardInteraction()
        startBadgePulseAnimation()

        if (!hasPlayedEntranceAnimation) {
            playEntranceAnimation()
            hasPlayedEntranceAnimation = true
        }
    }

    private fun playEntranceAnimation() {
        // 1. Header fades and slides down
        binding.llHeaderSection.alpha = 0f
        binding.llHeaderSection.translationY = -25f
        binding.llHeaderSection.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(450)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .start()

        // 2. Carbon Hero Card slides up smoothly
        binding.cardCarbonHero.alpha = 0f
        binding.cardCarbonHero.translationY = 50f
        binding.cardCarbonHero.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(550)
            .setStartDelay(100)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .start()

        // 3. Metric cards appear sequentially with stagger
        val metricCards = listOf(binding.cardScore, binding.cardPoints, binding.cardLevel, binding.cardStreak)
        metricCards.forEachIndexed { index, card ->
            card.alpha = 0f
            card.scaleX = 0.85f
            card.scaleY = 0.85f
            card.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(400)
                .setStartDelay((220 + index * 60).toLong())
                .setInterpolator(android.view.animation.OvershootInterpolator(1.1f))
                .start()
        }

        // 4. Daily challenge card fades and scales into view
        binding.cardDailyChallenge.alpha = 0f
        binding.cardDailyChallenge.scaleX = 0.95f
        binding.cardDailyChallenge.scaleY = 0.95f
        binding.cardDailyChallenge.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(450)
            .setStartDelay(460)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .start()

        // 5. Chart card appears
        binding.cardProgressChart.alpha = 0f
        binding.cardProgressChart.translationY = 40f
        binding.cardProgressChart.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(500)
            .setStartDelay(550)
            .setInterpolator(android.view.animation.DecelerateInterpolator())
            .start()
    }

    private fun startBadgePulseAnimation() {
        badgePulseAnimator = android.animation.ObjectAnimator.ofFloat(binding.badgeDailyChallenge, "alpha", 1f, 0.55f, 1f).apply {
            duration = 1800
            repeatCount = android.animation.ValueAnimator.INFINITE
            interpolator = android.view.animation.AccelerateDecelerateInterpolator()
            start()
        }
    }

    private fun setupChallengeCardInteraction() {
        binding.cardDailyChallenge.setOnClickListener {
            animateCardTapFeedback(it)
            val challenge = viewModel.activeChallenges.value?.firstOrNull()
            if (challenge != null) {
                showChallengeDetailsDialog(challenge)
            } else {
                AlertDialog.Builder(requireContext())
                    .setTitle("Daily Green Commute Challenge")
                    .setMessage("Log one zero-emission or public transit trip (walk, bicycle, bus, subway or train) today in Carbon Tracking to earn +50 sustainability points!")
                    .setPositiveButton("Go to Tracking") { _, _ ->
                        (activity as? MainActivity)?.navigateToTab(R.id.nav_tracking)
                    }
                    .setNegativeButton("Close", null)
                    .show()
            }
        }

        binding.btnEmptyStateTrack.setOnClickListener {
            (activity as? MainActivity)?.navigateToTab(R.id.nav_tracking)
        }
    }

    private fun animateCardTapFeedback(view: View) {
        view.animate()
            .scaleX(0.96f)
            .scaleY(0.96f)
            .setDuration(90)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(120)
                    .setInterpolator(android.view.animation.OvershootInterpolator(1.5f))
                    .start()
            }
            .start()
    }

    private fun showChallengeDetailsDialog(challenge: Challenge) {
        AlertDialog.Builder(requireContext())
            .setTitle(challenge.title)
            .setMessage("${challenge.description}\n\nCategory: ${challenge.category}\nReward: +${challenge.points} Points")
            .setPositiveButton("Start Tracking") { _, _ ->
                (activity as? MainActivity)?.navigateToTab(R.id.nav_tracking)
            }
            .setNegativeButton("Dismiss", null)
            .show()
    }

    private fun setupRecyclerViews() {
        recentActivitiesAdapter = UniversalAdapter(this)
        binding.rvRecentActivities.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRecentActivities.adapter = recentActivitiesAdapter

        achievementsAdapter = UniversalAdapter(this)
        binding.rvAchievements.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAchievements.adapter = achievementsAdapter

        dailyTipsAdapter = UniversalAdapter(this)
        binding.rvDailyTips.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDailyTips.adapter = dailyTipsAdapter
    }

    private fun setupChartAppearance() {
        binding.chartProgress.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            setDragEnabled(true)
            setScaleEnabled(true)
            setPinchZoom(true)
            setNoDataText("Log carbon activities to view your emissions trend.")
            setNoDataTextColor(Color.parseColor("#6B7C6B"))
            axisRight.isEnabled = false
            xAxis.textColor = Color.parseColor("#6B7C6B")
            axisLeft.textColor = Color.parseColor("#6B7C6B")
            legend.textColor = Color.parseColor("#1B2E1B")
        }
    }

    private fun animateEmissionsCounter(textView: android.widget.TextView, targetValue: Double) {
        val animator = android.animation.ValueAnimator.ofFloat(0f, targetValue.toFloat()).apply {
            duration = 900
            interpolator = android.view.animation.DecelerateInterpolator()
            addUpdateListener { anim ->
                val v = (anim.animatedValue as Float).toDouble()
                textView.text = "${NumberFormatter.formatDecimal(v)} kg"
            }
        }
        animator.start()
    }

    private fun animateIntegerCounter(textView: android.widget.TextView, targetValue: Int) {
        val current = textView.text?.toString()?.toIntOrNull() ?: 0
        val animator = android.animation.ValueAnimator.ofInt(current, targetValue).apply {
            duration = 750
            interpolator = android.view.animation.DecelerateInterpolator()
            addUpdateListener { anim ->
                textView.text = (anim.animatedValue as Int).toString()
            }
        }
        animator.start()
    }

    private fun setupClickListeners() {
        binding.btnRefreshDashboard.setOnClickListener {
            val uid = viewModel.currentUser.value?.id
            if (!uid.isNullOrBlank()) {
                viewModel.refreshDashboardData(uid)
            } else {
                viewModel.hydrateCurrentUser()
            }
        }

        binding.btnTrackActivity.setOnClickListener {
            animateCardTapFeedback(it)
            (activity as? MainActivity)?.navigateToTab(R.id.nav_tracking)
        }

        binding.btnViewProducts.setOnClickListener {
            animateCardTapFeedback(it)
            (activity as? MainActivity)?.navigateToTab(R.id.nav_products)
        }

        binding.btnViewTips.setOnClickListener {
            animateCardTapFeedback(it)
            (activity as? MainActivity)?.navigateToTab(R.id.nav_tips)
        }

        binding.btnViewProfile.setOnClickListener {
            animateCardTapFeedback(it)
            (activity as? MainActivity)?.navigateToTab(R.id.nav_profile)
        }

        // Tap feedback on metric cards
        binding.cardScore.setOnClickListener { animateCardTapFeedback(it) }
        binding.cardPoints.setOnClickListener { animateCardTapFeedback(it) }
        binding.cardLevel.setOnClickListener { animateCardTapFeedback(it) }
        binding.cardStreak.setOnClickListener { animateCardTapFeedback(it) }
    }

    private fun observeViewModel() {
        viewModel.currentUser.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                binding.tvWelcomeGreeting.text = "Hello, ${user.name.split(" ").firstOrNull() ?: "there"}"
                binding.tvWelcome.text = user.name

                // Animate points counter from current text to new value
                animateIntegerCounter(binding.tvTotalPoints, user.totalPoints)
                binding.tvLevel.text = user.level.toString()
                binding.tvStreakDays.text = "${user.streakDays}d"

                if (ValidationUtils.isValidUrl(user.profileImageUrl)) {
                    com.bumptech.glide.Glide.with(this)
                        .load(user.profileImageUrl)
                        .placeholder(R.drawable.ic_profile)
                        .circleCrop()
                        .into(binding.ivDashboardAvatar)
                }
            } else {
                binding.tvWelcomeGreeting.text = "Welcome to Ecovia"
                binding.tvWelcome.text = "Eco Explorer"
            }
        }

        viewModel.totalEmissions.observe(viewLifecycleOwner) { total ->
            animateEmissionsCounter(binding.tvCarbonFootprint, total)
            // Animate circular indicator: target progress based on emissions balance
            val targetProgress = (100 - (total.coerceAtMost(50.0) * 2)).toInt().coerceIn(10, 100)
            val anim = android.animation.ObjectAnimator.ofInt(binding.pbCarbonCircle, "progress", binding.pbCarbonCircle.progress, targetProgress)
            anim.duration = 850
            anim.interpolator = android.view.animation.DecelerateInterpolator()
            anim.start()
        }

        viewModel.weeklyEmissions.observe(viewLifecycleOwner) { weekly ->
            binding.tvWeeklyEmissions.text = "This week: ${weekly.formatEmission()}"
        }

        viewModel.monthlyEmissions.observe(viewLifecycleOwner) { monthly ->
            binding.tvMonthlyEmissions.text = "This month: ${monthly.formatEmission()}"
        }

        viewModel.sustainabilityScore.observe(viewLifecycleOwner) { score ->
            animateIntegerCounter(binding.tvSustainabilityScore, score)
        }

        viewModel.carbonFootprints.observe(viewLifecycleOwner) { footprints ->
            updateProgressChart(footprints)
            updateImpactSummary(footprints)
        }

        viewModel.trackingData.observe(viewLifecycleOwner) {
            refreshRecentActivitiesSection()
        }

        viewModel.goals.observe(viewLifecycleOwner) {
            refreshRecentActivitiesSection()
        }

        viewModel.tips.observe(viewLifecycleOwner) { tips ->
            if (tips.isNotEmpty()) {
                val dailyTip = SustainabilityUtils.generateDailyTip(tips) ?: tips.first()
                binding.tvDailyTipTitle.text = dailyTip.title
                binding.tvDailyTipContent.text = dailyTip.content
                binding.tvWeatherSuggestion.text = SustainabilityUtils.getEcoTipForWeather("sunny")
                dailyTipsAdapter.submitItems(tips.take(3).map { UniversalItem.TipItem(it) })
            } else {
                binding.tvDailyTipTitle.text = "Daily Sustainability Tip"
                binding.tvDailyTipContent.text = "Log your daily transport, energy, or diet choices to get personalized eco insights."
                binding.tvWeatherSuggestion.text = SustainabilityUtils.getEcoTipForWeather("sunny")
                dailyTipsAdapter.submitItems(emptyList())
            }
        }

        viewModel.achievements.observe(viewLifecycleOwner) {
            refreshAchievementsSection()
        }

        viewModel.userAchievements.observe(viewLifecycleOwner) {
            refreshAchievementsSection()
        }
    }

    private fun refreshRecentActivitiesSection() {
        val tracking = viewModel.trackingData.value.orEmpty()
            .take(4)
            .map { UniversalItem.TrackingDataItem(it) }
        val activeGoals = viewModel.goals.value.orEmpty()
            .filter { !it.isCompleted }
            .take(2)
            .map { UniversalItem.GoalItem(it) }

        val combined = tracking + activeGoals
        recentActivitiesAdapter.submitItems(combined)
        binding.tvNoActivities.visibility = if (combined.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun refreshAchievementsSection() {
        val allAchievements = viewModel.achievements.value.orEmpty()
        val unlockedIds = viewModel.userAchievements.value.orEmpty()
            .filter { it.isCompleted }
            .map { it.achievementId }
            .toSet()

        val displayItems = if (allAchievements.isNotEmpty()) {
            allAchievements.take(4).map { achievement ->
                UniversalItem.AchievementItem(
                    achievement.copy(isUnlocked = achievement.isUnlocked || unlockedIds.contains(achievement.id))
                )
            }
        } else {
            viewModel.userAchievements.value.orEmpty().take(4).map {
                UniversalItem.UserAchievementItem(it)
            }
        }

        achievementsAdapter.submitItems(displayItems)
        binding.tvNoAchievements.visibility = if (displayItems.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun updateProgressChart(footprints: List<CarbonFootprint>) {
        if (footprints.isEmpty()) {
            binding.chartProgress.visibility = View.GONE
            binding.llChartEmptyState.visibility = View.VISIBLE
            binding.chartProgress.clear()
            binding.chartProgress.invalidate()
            return
        }

        binding.chartProgress.visibility = View.VISIBLE
        binding.llChartEmptyState.visibility = View.GONE

        val sorted = footprints.sortedBy { it.date }.takeLast(7)
        val entries = sorted.mapIndexed { index, fp ->
            Entry(index.toFloat(), fp.totalEmissions.toFloat())
        }
        val labels = sorted.map { fp ->
            if (fp.date.length >= 10) fp.date.substring(5) else fp.date
        }

        val dataSet = LineDataSet(entries, "Daily CO2 Emissions (kg)").apply {
            color = Color.parseColor("#238B68")
            setCircleColor(Color.parseColor("#123D32"))
            circleHoleColor = Color.parseColor("#C4E86B")
            valueTextColor = Color.parseColor("#19372B")
            lineWidth = 2.8f
            circleRadius = 4.5f
            valueTextSize = 10f
            setDrawFilled(true)
            fillColor = Color.parseColor("#55A77A")
            fillAlpha = 65
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawHighlightIndicators(true)
            highLightColor = Color.parseColor("#238B68")
            highlightLineWidth = 1.5f
        }

        binding.chartProgress.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        binding.chartProgress.xAxis.granularity = 1f
        binding.chartProgress.data = LineData(dataSet)
        binding.chartProgress.animateY(850, com.github.mikephil.charting.animation.Easing.EaseInOutQuad)
        binding.chartProgress.invalidate()
    }

    private fun updateImpactSummary(footprints: List<CarbonFootprint>) {
        if (footprints.isEmpty()) {
            binding.llImpactSummary.visibility = View.GONE
            return
        }
        binding.llImpactSummary.visibility = View.VISIBLE
        binding.tvTransportEmissions.text = footprints.sumOf { it.transportationEmissions }.formatEmission()
        binding.tvEnergyEmissions.text = footprints.sumOf { it.energyEmissions }.formatEmission()
        binding.tvDietEmissions.text = footprints.sumOf { it.dietEmissions }.formatEmission()
        binding.tvWasteEmissions.text = footprints.sumOf { it.wasteEmissions }.formatEmission()
        binding.tvWaterEmissions.text = footprints.sumOf { it.waterEmissions }.formatEmission()
        binding.tvShoppingEmissions.text = footprints.sumOf { it.shoppingEmissions }.formatEmission()
    }

    override fun onItemClick(item: UniversalItem, position: Int) {
        when (item) {
            is UniversalItem.TipItem -> showTipDetailDialog(item.tip)
            is UniversalItem.TrackingDataItem -> (activity as? MainActivity)?.navigateToTab(R.id.nav_tracking)
            is UniversalItem.GoalItem -> (activity as? MainActivity)?.navigateToTab(R.id.nav_profile)
            is UniversalItem.AchievementItem -> showAchievementDialog(item.achievement)
            else -> Unit
        }
    }

    override fun onBookmarkClick(item: UniversalItem, position: Int) {
        if (item is UniversalItem.TipItem) {
            viewModel.toggleTipBookmark(item.tip)
        }
    }

    override fun onShareClick(item: UniversalItem, position: Int) {
        val shareText = when (item) {
            is UniversalItem.TipItem -> "GreenGauge Eco Tip: ${item.tip.title}\n${item.tip.content}"
            is UniversalItem.TrackingDataItem -> "I tracked ${item.trackingData.activityType} (${item.trackingData.emissions.formatEmission()}) on GreenGauge!"
            is UniversalItem.AchievementItem -> "Achievement on GreenGauge: ${item.achievement.title} (${item.achievement.points} pts)"
            is UniversalItem.GoalItem -> "My sustainability goal: ${item.goal.title}"
            else -> return
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(intent, "Share via"))
    }

    override fun onFavoriteClick(item: UniversalItem, position: Int) {
        if (item is UniversalItem.TipItem) {
            viewModel.likeTip(item.tip.id)
        }
    }

    override fun onPrimaryActionClick(item: UniversalItem, position: Int) {
        onItemClick(item, position)
    }

    private fun showTipDetailDialog(tip: Tip) {
        AlertDialog.Builder(requireContext())
            .setTitle(tip.title)
            .setMessage("${tip.content}\n\nDifficulty: ${tip.difficulty}\nImpact: ${tip.impactLevel}\nReward: +25 pts")
            .setPositiveButton("Mark Completed") { _, _ ->
                viewModel.markTipCompleted(tip)
            }
            .setNeutralButton(if (tip.isBookmarked) "Unbookmark" else "Bookmark") { _, _ ->
                viewModel.toggleTipBookmark(tip)
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showAchievementDialog(achievement: Achievement) {
        AlertDialog.Builder(requireContext())
            .setTitle(achievement.title)
            .setMessage("${achievement.description}\n\nPoints: ${achievement.points}\nStatus: ${if (achievement.isUnlocked) "Unlocked" else "Locked"}")
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        badgePulseAnimator?.cancel()
        badgePulseAnimator = null
        _binding = null
    }
}
