package com.newtube.mobile.ui.browse;

import android.app.Activity;
import android.view.View;

import androidx.annotation.NonNull;

import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.newtube.mobile.ui.common.GlassChipTrack;
import com.newtube.mobile.ui.common.GlassSource;

import java.util.ArrayList;
import java.util.List;

/**
 * YouTube-style Category Filter Chip Bar for the Home screen header.
 *
 * <p>SyTube liquid glass (from SAMPLE-TEMA MeeTube): the chips are the sample's
 * {@link GlassChipTrack} — one frosted glass segment over the page (or separate pills, per
 * Glass.chipStyle) — driven by this fixed category list. Tapping a pill triggers section
 * navigation through {@code BrowsePresenter} and glides the pill into focus.</p>
 */
public class CategoryChipBar {

    public interface Listener {
        void onCategorySelected(int sectionId);
    }

    public static final class CategoryItem {
        public final int sectionId;
        public final int titleResId;

        public CategoryItem(int sectionId, int titleResId) {
            this.sectionId = sectionId;
            this.titleResId = titleResId;
        }
    }

    private final Listener mListener;
    private final GlassChipTrack mTrack;
    private int mSelectedSectionId = MediaGroup.TYPE_HOME;

    private static final List<CategoryItem> CATEGORIES = new ArrayList<>();
    static {
        CATEGORIES.add(new CategoryItem(MediaGroup.TYPE_HOME, R.string.mobile_category_all));
        CATEGORIES.add(new CategoryItem(MediaGroup.TYPE_GAMING, R.string.header_gaming));
        CATEGORIES.add(new CategoryItem(MediaGroup.TYPE_MUSIC, R.string.header_music));
        CATEGORIES.add(new CategoryItem(MediaGroup.TYPE_NEWS, R.string.header_news));
        CATEGORIES.add(new CategoryItem(MediaGroup.TYPE_LIVE, R.string.header_live));
        CATEGORIES.add(new CategoryItem(MediaGroup.TYPE_SPORTS, R.string.header_sports));
        CATEGORIES.add(new CategoryItem(MediaGroup.TYPE_TRENDING, R.string.header_trending));
        CATEGORIES.add(new CategoryItem(MediaGroup.TYPE_KIDS_HOME, R.string.header_kids_home));
        CATEGORIES.add(new CategoryItem(MediaGroup.TYPE_CHANNEL_UPLOADS, R.string.header_channels));
    }

    public CategoryChipBar(@NonNull Activity activity, @NonNull Listener listener) {
        mListener = listener;
        mTrack = activity.findViewById(R.id.mobile_category_scroll);
        if (mTrack == null) {
            return;
        }
        List<CharSequence> labels = new ArrayList<>();
        for (CategoryItem item : CATEGORIES) {
            labels.add(activity.getString(item.titleResId));
        }
        mTrack.setChips(labels);
        View blurTarget = activity.findViewById(R.id.mobile_blur_target);
        if (blurTarget instanceof GlassSource) {
            mTrack.setGlassSource((GlassSource) blurTarget);
        }
        mTrack.setOnPicked(index -> {
            if (index < 0 || index >= CATEGORIES.size()) {
                return;
            }
            int sectionId = CATEGORIES.get(index).sectionId;
            if (mSelectedSectionId != sectionId) {
                mSelectedSectionId = sectionId;
                mListener.onCategorySelected(sectionId);
            }
        });
        mTrack.setSelected(indexOf(MediaGroup.TYPE_HOME));
    }

    private static int indexOf(int sectionId) {
        for (int i = 0; i < CATEGORIES.size(); i++) {
            if (CATEGORIES.get(i).sectionId == sectionId) {
                return i;
            }
        }
        return -1;
    }

    public void selectCategory(int sectionId) {
        int index = indexOf(sectionId);
        if (index < 0 || mTrack == null) {
            return;
        }
        mSelectedSectionId = sectionId;
        mTrack.setSelected(index);
    }

    public int getSelectedSectionId() {
        return mSelectedSectionId;
    }

    public boolean isCategorySupported(int sectionId) {
        return indexOf(sectionId) >= 0;
    }

    public void setVisibility(int visibility) {
        if (mTrack != null) {
            mTrack.setVisibility(visibility);
        }
    }

    public int getVisibility() {
        return mTrack != null ? mTrack.getVisibility() : View.GONE;
    }
}
