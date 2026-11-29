package com.example.studmate.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.studmate.domain.Catalog
import com.example.studmate.ui.components.Banner
import com.example.studmate.ui.components.BannerTone
import com.example.studmate.ui.components.Caption
import com.example.studmate.ui.components.PickerField
import com.example.studmate.ui.components.ProgressBar
import com.example.studmate.ui.components.SelectChip
import com.example.studmate.ui.components.SmButton
import com.example.studmate.ui.components.SmIconButton
import com.example.studmate.ui.components.Space
import com.example.studmate.ui.components.emoji
import com.example.studmate.ui.viewmodel.AuthViewModel

/** Three short steps for a new user: campus → study program → interests. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    viewModel: AuthViewModel,
    onFinished: () -> Unit,
) {
    val user by viewModel.currentUser.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    var step by remember { mutableIntStateOf(0) }
    var university by remember { mutableStateOf(user?.university.orEmpty()) }
    var faculty by remember { mutableStateOf(user?.faculty.orEmpty()) }
    var major by remember { mutableStateOf(user?.major.orEmpty()) }
    var semester by remember { mutableIntStateOf(user?.semester?.takeIf { it in 1..8 } ?: 1) }
    var interests by remember { mutableStateOf(user?.interests.orEmpty().toSet()) }

    LaunchedEffect(user?.onboarded) { if (user?.onboarded == true) onFinished() }

    val canContinue = when (step) {
        0 -> university.isNotBlank()
        1 -> major.isNotBlank()
        else -> interests.isNotEmpty()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = Space.m, vertical = Space.xs), verticalAlignment = Alignment.CenterVertically) {
            if (step > 0) SmIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali", { step-- })
            Spacer(Modifier.weight(1f))
            Caption("Langkah ${step + 1} dari 3")
        }
        ProgressBar((step + 1) / 3f, Modifier.padding(horizontal = Space.screen))

        AnimatedContent(
            targetState = step,
            transitionSpec = { (slideInHorizontally { it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 4 } + fadeOut()) },
            modifier = Modifier.weight(1f),
            label = "onboarding-step",
        ) { s ->
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Space.screen, vertical = Space.l),
            ) {
                when (s) {
                    0 -> {
                        Text("Hai ${user?.name?.substringBefore(' ') ?: ""}! Kamu kuliah di mana? 🎓", style = MaterialTheme.typography.displaySmall)
                        Spacer(Modifier.height(Space.xs))
                        Caption("Kami tampilkan kelas dari kakak tingkat di kampusmu lebih dulu.")
                        Spacer(Modifier.height(Space.l))
                        PickerField("Universitas", university, Catalog.universities, { university = it }, placeholder = "Pilih universitas")
                        Spacer(Modifier.height(Space.m))
                        PickerField("Fakultas", faculty, Catalog.faculties, { faculty = it }, placeholder = "Pilih fakultas (opsional)")
                    }
                    1 -> {
                        Text("Jurusan dan semestermu?", style = MaterialTheme.typography.displaySmall)
                        Spacer(Modifier.height(Space.xs))
                        Caption("Biar rekomendasi mata kuliahnya pas dengan tingkatmu.")
                        Spacer(Modifier.height(Space.l))
                        PickerField("Program studi", major, Catalog.majors, { major = it }, placeholder = "Pilih program studi")
                        Spacer(Modifier.height(Space.l))
                        Text("Semester", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(Space.xs))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                            (1..8).forEach { SelectChip("$it", semester == it, { semester = it }) }
                        }
                    }
                    else -> {
                        Text("Mau didampingi di mata kuliah apa?", style = MaterialTheme.typography.displaySmall)
                        Spacer(Modifier.height(Space.xs))
                        Caption("Pilih minimal satu. Bisa diubah kapan saja.")
                        Spacer(Modifier.height(Space.l))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                            Catalog.interests.forEach { item ->
                                SelectChip(
                                    item, item in interests,
                                    { interests = if (item in interests) interests - item else interests + item },
                                    leading = Catalog.interestCategory[item]?.emoji,
                                )
                            }
                        }
                    }
                }
            }
        }

        uiState.error?.let { Banner(it, Modifier.padding(horizontal = Space.screen), tone = BannerTone.Error) }
        SmButton(
            if (step < 2) "Lanjut" else "Simpan & mulai belajar",
            {
                if (step < 2) step++
                else viewModel.completeOnboarding(university.trim(), faculty.trim(), major.trim(), semester, interests.toList())
            },
            Modifier.fillMaxWidth().padding(Space.screen),
            enabled = canContinue,
            loading = uiState.isLoading,
        )
    }
}
