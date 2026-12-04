package com.nira.app.character;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Choreographer;
import android.view.SurfaceView;
import android.view.View;
import android.widget.FrameLayout;

import com.google.android.filament.Engine;
import com.google.android.filament.android.UiHelper;
import com.google.android.filament.utils.Manipulator;
import com.google.android.filament.utils.ModelViewer;
import com.google.android.filament.utils.Utils;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;

/** Filament GLB proof-of-concept with the existing 2D avatar retained as fallback. */
public final class FilamentAvatarView extends FrameLayout implements Choreographer.FrameCallback {
    private final CharacterView fallback;
    private SurfaceView surfaceView;
    private ModelViewer viewer;
    private boolean rendering;
    private boolean attempted;

    static { Utils.INSTANCE.init(); }

    public FilamentAvatarView(Context context) { this(context, null); }

    public FilamentAvatarView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setClipChildren(true);
        fallback = new CharacterView(context);
        fallback.setOutfit(CharacterSpec.Outfit.CASUAL);
        addView(fallback, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        setBackgroundColor(android.graphics.Color.TRANSPARENT);
    }

    public void setOutfit(CharacterSpec.Outfit outfit) { fallback.setOutfit(outfit); }
    public void setActivity(CharacterAnimator.Activity activity) { fallback.setActivity(activity); }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!attempted) {
            attempted = true;
            initializeViewer();
        }
        startFrames();
    }

    private void initializeViewer() {
        try {
            surfaceView = new SurfaceView(getContext());
            surfaceView.setVisibility(View.INVISIBLE);
            addView(surfaceView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            Manipulator camera = new Manipulator.Builder()
                    .targetPosition(0f, 0f, 0f)
                    .viewport(1, 1)
                    .orbitHomePosition(0f, 0f, 7f)
                    .build(Manipulator.Mode.ORBIT);
            viewer = new ModelViewer(surfaceView, Engine.create(),
                    new UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK), camera);
            surfaceView.setOnTouchListener(viewer);
            try (InputStream input = getContext().getAssets().open("nira_test_sphere.glb");
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] chunk = new byte[8192];
                int count;
                while ((count = input.read(chunk)) != -1) output.write(chunk, 0, count);
                viewer.loadModelGlb(ByteBuffer.wrap(output.toByteArray()));
                if (viewer.getAsset() != null) {
                    surfaceView.setVisibility(View.VISIBLE);
                    fallback.setVisibility(View.INVISIBLE);
                } else {
                    surfaceView.setVisibility(View.GONE);
                    fallback.setVisibility(View.VISIBLE);
                }
            }
        } catch (Throwable error) {
            if (surfaceView != null) surfaceView.setVisibility(View.GONE);
            fallback.setVisibility(View.VISIBLE);
            viewer = null;
        }
    }

    private void startFrames() {
        if (!rendering) {
            rendering = true;
            Choreographer.getInstance().postFrameCallback(this);
        }
    }

    private void stopFrames() {
        rendering = false;
        Choreographer.getInstance().removeFrameCallback(this);
    }

    @Override public void doFrame(long frameTimeNanos) {
        if (!rendering) return;
        if (viewer != null && surfaceView != null && surfaceView.getVisibility() == View.VISIBLE) {
            try { viewer.render(frameTimeNanos); }
            catch (Throwable error) {
                surfaceView.setVisibility(View.GONE);
                fallback.setVisibility(View.VISIBLE);
                viewer = null;
            }
        }
        Choreographer.getInstance().postFrameCallback(this);
    }

    @Override protected void onDetachedFromWindow() {
        stopFrames();
        super.onDetachedFromWindow();
        // ModelViewer's SurfaceView detach callback owns native-resource teardown.
    }
}
