package com.example.fixpc.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.fixpc.FixPcApplication
import com.example.fixpc.R
import com.example.fixpc.model.DiagnosisStep
import com.example.fixpc.model.Problem

import android.widget.ImageButton

import android.widget.Toast
import com.example.fixpc.model.FavoriteSolution

class DiagnosisFragment : Fragment() {

    private val args: DiagnosisFragmentArgs by navArgs()
    
    private val viewModel: FixPcViewModel by viewModels {
        val app = requireActivity().application as FixPcApplication
        FixPcViewModelFactory(
            app.knowledgeRepository,
            app.historyRepository,
            app.aiRepository,
            app.computerProfileRepository,
            app.favoritesRepository
        )
    }

    private var currentProblem: Problem? = null
    private var currentStep: DiagnosisStep? = null
    
    private lateinit var btnBack: ImageButton
    private lateinit var tvTitle: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var tvExplanation: TextView
    private lateinit var btnYes: Button
    private lateinit var btnNo: Button
    private lateinit var btnUnknown: Button
    private lateinit var tvResult: TextView
    private lateinit var layoutFinishButtons: View
    private lateinit var btnFinish: Button
    private lateinit var btnFavDiag: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_diagnosis, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        btnBack = view.findViewById(R.id.btn_back)
        tvTitle = view.findViewById(R.id.tv_diagnosis_title)
        tvQuestion = view.findViewById(R.id.tv_question)
        tvExplanation = view.findViewById(R.id.tv_explanation)
        btnYes = view.findViewById(R.id.btn_yes)
        btnNo = view.findViewById(R.id.btn_no)
        btnUnknown = view.findViewById(R.id.btn_unknown)
        tvResult = view.findViewById(R.id.tv_result)
        layoutFinishButtons = view.findViewById(R.id.layout_finish_buttons)
        btnFinish = view.findViewById(R.id.btn_finish)
        btnFavDiag = view.findViewById(R.id.btn_fav_diag)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        
        currentProblem = viewModel.getProblem(args.problemId)
        
        if (currentProblem != null && currentProblem!!.diagnosisSteps.isNotEmpty()) {
            tvTitle.text = currentProblem!!.title
            showStep(currentProblem!!.diagnosisSteps.first())
        } else {
            tvQuestion.text = "Проблема не найдена или нет шагов диагностики."
            hideButtons()
        }

        btnYes.setOnClickListener { navigateToStep(currentStep?.yesNextStepId) }
        btnNo.setOnClickListener { navigateToStep(currentStep?.noNextStepId) }
        btnUnknown.setOnClickListener { navigateToStep(currentStep?.unknownNextStepId) }
        
        btnFinish.setOnClickListener {
            findNavController().navigateUp()
        }

        btnFavDiag.setOnClickListener {
            val prob = currentProblem ?: return@setOnClickListener
            val stableId = "diag_${prob.id}"
            val favSolution = FavoriteSolution(
                id = stableId,
                sourceId = stableId,
                title = prob.title,
                description = tvResult.text.toString(),
                content = prob.solutions.joinToString("\n• ", prefix = "Шаги:\n• "),
                category = "Диагностика",
                sourceType = "DIAGNOSIS"
            )
            viewModel.toggleFavorite(favSolution) { isNowFav ->
                val msg = if (isNowFav) "Добавлено в избранное" else "Удалено из избранного"
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showStep(step: DiagnosisStep) {
        currentStep = step
        tvQuestion.text = step.question
        tvExplanation.text = step.explanation ?: ""
    }

    private fun navigateToStep(nextStepId: String?) {
        if (nextStepId == null) return
        
        if (nextStepId.startsWith("end_")) {
            finishDiagnosis(nextStepId)
        } else {
            val step = currentProblem?.diagnosisSteps?.find { it.id == nextStepId }
            if (step != null) {
                showStep(step)
            } else {
                finishDiagnosis("error")
            }
        }
    }

    private fun finishDiagnosis(resultCode: String) {
        hideButtons()
        tvExplanation.visibility = View.GONE
        tvQuestion.visibility = View.GONE
        
        tvResult.visibility = View.VISIBLE
        layoutFinishButtons.visibility = View.VISIBLE
        
        val resultSummary = when (resultCode) {
            "end_resolved" -> "Проблема решена! Отлично!"
            "end_connect_network" -> "Подключите кабель питания/сети или переподключитесь к Wi-Fi."
            "end_provider" -> "Вероятно, проблема на стороне провайдера. Попробуйте позвонить в поддержку."
            "end_dns" -> "Рекомендуем прописать DNS (8.8.8.8) или выполните сброс сети (ipconfig /flushdns)."
            "end_virus" -> "Рекомендуем выполнить полную проверку антивирусом."
            "end_high_usage" -> "Завершите загружающие систему процессы в Диспетчере задач или проверьте автозагрузку."
            "end_disk_full" -> "Освободите место на диске C:. Очистите корзину и временные файлы."
            "end_ssd_upgrade" -> "Для ускорения работы рекомендуется установить SSD-накопитель и добавить ОЗУ."
            "end_rollback_driver" -> "Откатите недавно установленные драйверы или обновления."
            "end_system_restore" -> "Воспользуйтесь восстановлением системы (точки восстановления Windows)."
            "end_monitor_gpu" -> "Проверьте кабель от монитора к системному блоку и видеокарту."
            "end_power_supply" -> "Проверьте кабель питания, розетку и блок питания ПК."
            "end_plug_audio" -> "Проверьте подключение колонок/наушников к аудиовыходу (зеленый разъем)."
            "end_audio_driver" -> "Обновите или переустановите звуковой драйвер (Realtek)."
            "end_audio_services" -> "Перезапустите службу Windows Audio в службах системы."
            "end_select_device" -> "Выберите правильное устройство воспроизведения в настройках звука."
            "end_clean_dust" -> "Рекомендуется очистить системный блок от пыли."
            "end_dust_paste" -> "Необходимо очистить кулер от пыли и заменить термопасту."
            "end_cooler_hardware" -> "Проверьте вращение кулера охлаждения и его крепления."
            else -> "Диагностика завершена. Рекомендуем обратиться к специалисту."
        }
        
        val solutions = currentProblem?.solutions
        val fullResult = if (!solutions.isNullOrEmpty()) {
            val formattedSolutions = solutions.joinToString("\n• ", prefix = "\n\nРекомендуемые шаги:\n• ")
            "$resultSummary$formattedSolutions"
        } else {
            resultSummary
        }
        
        tvResult.text = fullResult
        
        currentProblem?.let {
            viewModel.saveDiagnosisResult(it, resultSummary)
        }
    }

    private fun hideButtons() {
        btnYes.visibility = View.GONE
        btnNo.visibility = View.GONE
        btnUnknown.visibility = View.GONE
    }
}
