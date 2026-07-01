package com.echolens.app.ui.common

import android.content.Context
import android.util.AttributeSet
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.echolens.app.R

class EmptyStateView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    val ivIllustration: ImageView
    val tvEmptyTitle: TextView
    val tvEmptySubtitle: TextView

    init {
        inflate(context, R.layout.view_empty_state, this)
        ivIllustration = findViewById(R.id.ivIllustration)
        tvEmptyTitle = findViewById(R.id.tvEmptyTitle)
        tvEmptySubtitle = findViewById(R.id.tvEmptySubtitle)
    }

    fun show(title: String, subtitle: String, illustrationRes: Int = 0) {
        tvEmptyTitle.text = title
        tvEmptySubtitle.text = subtitle
        if (illustrationRes != 0) ivIllustration.setImageResource(illustrationRes)
    }
}
