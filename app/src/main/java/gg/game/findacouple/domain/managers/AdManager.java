package gg.game.findacouple.domain.managers;

import android.content.Context;
import android.util.DisplayMetrics;
import android.view.ViewTreeObserver;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import gg.game.findacouple.BuildConfig;
import com.yandex.mobile.ads.banner.BannerAdEventListener;
import com.yandex.mobile.ads.banner.BannerAdSize;
import com.yandex.mobile.ads.banner.BannerAdView;
import com.yandex.mobile.ads.common.AdRequest;
import com.yandex.mobile.ads.common.AdRequestError;
import com.yandex.mobile.ads.common.ImpressionData;

import dagger.hilt.android.qualifiers.ApplicationContext;

/**
 * Менеджер для управления рекламой
 * Отвечает за загрузку и отображение баннерной рекламы
 */
public class AdManager {
    private final Context context;
    private BannerAdView mBannerAd = null;

    /**
     * Конструктор менеджера управеления рекламой
     *
     * @param context контекст приложения
     */
    public AdManager(@ApplicationContext Context context) {
        this.context = context;
    }

    /**
     * Инициализация баннерной рекламы
     * Ожидание получения баннером своих реальных размеров на экране,
     * после чего загружается реклама соответствующего размера
     *
     * @param banner представление баннера для инициализации
     */
    public void initializeBanner(BannerAdView banner) {
        banner.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        // Убираем слушателя, чтобы избежать многократных вызовов
                        banner.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        // Теперь баннер имеет реальные размеры, можно загружать рекламу
                        mBannerAd = loadBannerAd(getAdSize(banner), banner);
                    }
                }
        );
    }

    /**
     * Определяет оптимальный размер баннера на основе доступной ширины
     *
     * @param banner представление баннера для расчёта размера
     * @return размер баннера, адаптированный под доступное пространство
     */
    private BannerAdSize getAdSize(BannerAdView banner) {
        final DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        // Расчёт ширины рекламы с учётом отступов в контейнере
        int adWidthPixels = banner.getWidth();
        if (adWidthPixels == 0) {
            // Если макет ещё не сформирован, используем полную ширину экрана
            adWidthPixels = displayMetrics.widthPixels;
        }
        final int adWidth = Math.round(adWidthPixels / displayMetrics.density);

        return BannerAdSize.stickySize(context, adWidth);
    }

    /**
     * Загружает баннерную рекламу с указанным размером
     *
     * @param adSize размер баннера
     * @param banner представление баннера для загрузки рекламы
     * @return загруженное представление баннера
     */
    @NonNull
    private BannerAdView loadBannerAd(@NonNull final BannerAdSize adSize, BannerAdView banner) {
        banner.setAdSize(adSize);
        //Идентификатор рекламного блока
        banner.setAdUnitId(BuildConfig.AD_BANNER_ID);
        banner.setBannerAdEventListener(new BannerAdEventListener() {
            @Override
            public void onAdLoaded() {
                // Вызывается при успешной загрузке рекламы
            }

            @Override
            public void onAdFailedToLoad(@NonNull final AdRequestError adRequestError) {
                // Вызывается при ошибке загрузки рекламы
                // Не рекомендуется пытаться загрузить новую рекламу из этого метода
            }

            @Override
            public void onAdClicked() {
                // Вызывается при регистрации клика по рекламе
            }

            @Override
            public void onLeftApplication() {
                // Вызывается, когда пользователь покидает приложение после клика по рекламе
            }

            @Override
            public void onReturnedToApplication() {
                // Вызывается, когда пользователь возвращается в приложение после клика
            }

            @Override
            public void onImpression(@Nullable ImpressionData impressionData) {
                // Вызывается при регистрации показа рекламы
            }
        });
        final AdRequest adRequest = new AdRequest.Builder()
                // Методы AdRequest.Builder можно использовать для настройки параметров запроса
                .build();
        banner.loadAd(adRequest);
        return banner;
    }

    /**
     * Освобождает ресурсы, связанные с рекламой
     * Вызывается уничтожении активности
     */
    public void destroy() {
        if (mBannerAd != null) {
            mBannerAd.destroy();
        }
    }
}
