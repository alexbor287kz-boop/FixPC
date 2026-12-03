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

class DiagnosisFragment : Fragment() {

    private val args: DiagnosisFragmentArgs by navArgs()
    
    private val viewModel: FixPcViewModel by viewModels {
        val app = requireActivity().application as FixPcApplication
        FixPcViewModelFactory(app.knowledgeRepository, app.historyRepository, app.aiRepository)
    }

    private var currentProblem: Problem? = null
    private var currentStep: DiagnosisStep? = null
    
    private lateinit var tvTitle: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var tvExplanation: TextView
    private lateinit var btnYes: Button
    private lateinit var btnNo: Button
    private lateinit var btnUnknown: Button
    private lateinit var tvResult: TextView
    private lateinit var btnFinish: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_diagnosis, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        tvTitle = view.findViewById(R.id.tv_diagnosis_title)
        tvQuestion = view.findViewById(R.id.tv_question)
        tvExplanation = view.findViewById(R.id.tv_explanation)
        btnYes = view.findViewById(R.id.btn_yes)
        btnNo = view.findViewById(R.id.btn_no)
        btnUnknown = view.findViewById(R.id.btn_unknown)
        tvResult = view.findViewById(R.id.tv_result)
        btnFinish = view.findViewById(R.id.btn_finish)
        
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
        btnFinish.visibility = View.VISIBLE
        
        val resultText = when (resultCode) {
            "end_resolved" -> "Проблема решена! Отлично!"
            "end_provider" -> "Вероятно, проблема на стороне провайдера. Попробуйте позвонить в поддержку."
            "end_dns" -> "Рекомендуем прописать DNS вручную или сбросить настройки сети."
            "end_virus" -> "Рекомендуем выполнить полную проверку антивирусом."
            else -> "Диагностика завершена. Рекомендуем обратиться к специалисту."
        }
        
        tvResult.text = resultText
        
        currentProblem?.let {
            viewModel.saveDiagnosisResult(it, resultText)
        }
    }

    private fun hideButtons() {
        btnYes.visibility = View.GONE
        btnNo.visibility = View.GONE
        btnUnknown.visibility = View.GONE
    }
}
