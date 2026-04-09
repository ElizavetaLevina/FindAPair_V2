package gg.game.findacouple.domain.managers;

import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.content.Context;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.qualifiers.ApplicationContext;
import gg.game.findacouple.R;

/**
 * Менеджер для управления анимациями карт
 * Отвечает за создание анимаций переворота и их жизненный цикл
 * Основные функции:
 *  - Создание анимаций переворота карт
 *  - Отслеживание активных анимаций
 *  - Отмена анимаций при необходимости
 */
public class AnimationManager {
    private final Context context;
    private final List<AnimatorSet> activeAnimations = new ArrayList<>();

    public AnimationManager(@ApplicationContext Context context) {
        this.context = context;
    }

    /**
     * Создаёт и возвращает анимацию переворота на лицевую сторону карты
     * Анимация автоматически добавляется в список активных для последующей отмены
     *
     * @return новая анимация переворота
     */
    public AnimatorSet getFrontAnim() {
        AnimatorSet animator = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.front_animator);
        activeAnimations.add(animator);
        return animator;
    }

    /**
     * Создаёт и возвращает анимацию переворота карты рубашкой вверх
     * Анимация автоматически добавляется в список активных для последующей отмены
     *
     * @return новая анимация переворота
     */
    public AnimatorSet getBackAnim() {
        AnimatorSet animator = (AnimatorSet) AnimatorInflater.loadAnimator(context, R.animator.back_animator);
        activeAnimations.add(animator);
        return animator;
    }

    /**
     * Отменяет все активные анимации и очищает список
     * Используется для предотвращения утечек памяти при уничтожении активности.
     */
    public void cancelAllAnimations() {
        for (AnimatorSet animator: activeAnimations) {
            if (animator != null && animator.isRunning())
                animator.cancel();
        }
        activeAnimations.clear();
    }
}