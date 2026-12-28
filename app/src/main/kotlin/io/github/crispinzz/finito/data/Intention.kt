package io.github.crispinzz.finito.data

import androidx.annotation.StringRes
import io.github.crispinzz.finito.R

/** Finishes the sentence "when the feed ends, I will…". Saved by name so it survives a language change. */
enum class Intention(@StringRes val text: Int) {
    Sleep(R.string.then_sleep), Read(R.string.then_read), Study(R.string.then_study),
    Move(R.string.then_move), People(R.string.then_people), Rest(R.string.then_rest),
}
