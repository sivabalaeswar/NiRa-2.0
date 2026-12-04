package com.nira.app.character;

/**
 * NiRa-owned lightweight animation state controller.
 *
 * Architecture follows the separation used by the audited Your Friend character stack:
 * character state is kept outside the renderer so a future GLB/Filament view can consume
 * the same activity and expression signals. This implementation is an interim 2D preview.
 */
public final class CharacterAnimator {
    public enum Activity { IDLE, LISTENING, THINKING, SPEAKING }
    public enum Expression { NEUTRAL, HAPPY, THINKING, SURPRISED, SAD, ANGRY, WINK }

    private Activity activity = Activity.IDLE;
    private Expression expression = Expression.NEUTRAL;
    private float elapsed;
    private float blinkPhase = -1f;
    private float nextBlink = 2.2f;
    private float mouth = 0f;

    public Activity getActivity() { return activity; }
    public Expression getExpression() { return expression; }
    public float getElapsed() { return elapsed; }
    public float getMouth() { return mouth; }
    public float getBlink() { return blinkPhase < 0f ? 0f : (float) Math.sin(blinkPhase * Math.PI); }

    public void setActivity(Activity value) {
        activity = value == null ? Activity.IDLE : value;
        if (activity != Activity.SPEAKING) mouth = 0f;
    }

    public void setExpression(Expression value) {
        expression = value == null ? Expression.NEUTRAL : value;
    }

    public void update(float deltaSeconds) {
        float dt = Math.max(0f, Math.min(0.06f, deltaSeconds));
        elapsed += dt;
        if (blinkPhase >= 0f) {
            blinkPhase += dt / 0.16f;
            if (blinkPhase >= 1f) {
                blinkPhase = -1f;
                nextBlink = 1.8f + ((elapsed * 17f) % 2.1f);
            }
        } else {
            nextBlink -= dt;
            if (nextBlink <= 0f && activity != Activity.THINKING) blinkPhase = 0f;
        }
        if (activity == Activity.SPEAKING) {
            mouth = 0.15f + 0.65f * Math.abs((float) Math.sin(elapsed * 8.4f));
        } else {
            mouth = 0f;
        }
    }

    public float getBreath() {
        return (float) Math.sin(elapsed * (activity == Activity.SPEAKING ? 2.0f : 1.45f));
    }

    public float getFloat() {
        return (float) Math.sin(elapsed * 0.85f);
    }
}
