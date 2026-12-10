package ru.murmuring.findapair.domain.managers;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.content.Context;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.android.scopes.ActivityScoped;
import ru.murmuring.findapair.R;

/**
 * Менеджер для управления анимациями карт
 * Отвечает за создание анимаций переворота и их жизненный цикл
 * Основные функции:
 *  - Создание анимаций переворота карт
 *  - Отслеживание активных анимаций
 *  - Отмена анимаций при необходимости
 */
@ActivityScoped
public class AnimationManager {
    private final Context context;
    private final List<AnimatorSet> activeAnimations = new ArrayList<>();
    private final AnimatorListenerAdapter animationListener = new AnimatorListenerAdapter() {
        @Override
        public void onAnimationEnd(Animator animation) {
            activeAnimations.remove(animation);
        }
    };

    @Inject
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
        return createAnimation(R.animator.front_animator);
    }

    /**
     * Создаёт и возвращает анимацию переворота карты рубашкой вверх
     * Анимация автоматически добавляется в список активных для последующей отмены
     *
     * @return новая анимация переворота
     */
    public AnimatorSet getBackAnim() {
        return createAnimation(R.animator.back_animator);
    }

    private AnimatorSet createAnimation(int resourceId) {
        AnimatorSet animator = (AnimatorSet) AnimatorInflater.loadAnimator(context, resourceId);
        animator.addListener(animationListener);
        activeAnimations.add(animator);
        return animator;
    }

    /**
     * Отменяет все активные анимации и очищает список
     * Используется для предотвращения утечек памяти при уничтожении активности.
     */
    public void cancelAllAnimations() {
        for (AnimatorSet animator : new ArrayList<>(activeAnimations)) {
            animator.cancel();
        }
        activeAnimations.clear();
    }
}
