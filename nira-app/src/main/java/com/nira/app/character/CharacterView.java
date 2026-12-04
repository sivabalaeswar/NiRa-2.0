package com.nira.app.character;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.os.SystemClock;

/**
 * NiRa character renderer boundary. The first milestone uses an original procedural 2D preview
 * with idle breathing/blinking and outfit colour variants. It is deliberately isolated so a
 * production GLB/Filament renderer can replace this view without changing chat or agent code.
 */
public final class CharacterView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final CharacterAnimator animator = new CharacterAnimator();
    private CharacterSpec.Outfit outfit = CharacterSpec.Outfit.CASUAL;
    private long lastFrame;
    private boolean attached;

    private final int hair = Color.rgb(35, 20, 24);
    private final int skin = Color.rgb(224, 164, 128);
    private final int skinShade = Color.rgb(190, 121, 94);
    private final int gold = Color.rgb(226, 181, 91);

    public CharacterView(Context context) { super(context); init(); }
    public CharacterView(Context context, AttributeSet attrs) { super(context, attrs); init(); }

    private void init() {
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        setContentDescription("NiRa animated character preview");
    }

    public CharacterAnimator animator() { return animator; }
    public void setActivity(CharacterAnimator.Activity activity) { animator.setActivity(activity); }
    public void setExpression(CharacterAnimator.Expression expression) { animator.setExpression(expression); invalidate(); }
    public void setOutfit(CharacterSpec.Outfit value) { outfit = value == null ? CharacterSpec.Outfit.CASUAL : value; invalidate(); }
    public CharacterSpec.Outfit getOutfit() { return outfit; }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        lastFrame = SystemClock.uptimeMillis();
        postInvalidateOnAnimation();
    }

    @Override protected void onDetachedFromWindow() {
        attached = false;
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (attached) {
            long now = SystemClock.uptimeMillis();
            float dt = lastFrame == 0 ? 0.016f : (now - lastFrame) / 1000f;
            lastFrame = now;
            animator.update(dt);
            postInvalidateDelayed(33);
        }

        float unit = Math.min(getWidth() / 250f, getHeight() / 500f);
        if (unit <= 0) return;
        canvas.save();
        canvas.translate((getWidth() - 250f * unit) / 2f, (getHeight() - 500f * unit) / 2f);
        canvas.scale(unit, unit);
        float breath = animator.getBreath();
        canvas.translate(0, breath * 1.8f);
        drawHairBack(canvas);
        drawBody(canvas);
        drawHead(canvas);
        drawHairFront(canvas);
        drawDetails(canvas);
        canvas.restore();
    }

    private int outfitColor() {
        switch (outfit) {
            case TRADITIONAL: return Color.rgb(105, 22, 49);
            case MODERN: return Color.rgb(27, 29, 38);
            case INTIMACY: return Color.rgb(112, 27, 57);
            default: return Color.rgb(239, 230, 215);
        }
    }

    private void drawHairBack(Canvas c) {
        paint.setColor(hair);
        Path p = new Path();
        p.moveTo(69, 122); p.cubicTo(38, 68, 67, 17, 124, 18);
        p.cubicTo(189, 8, 215, 62, 190, 139);
        p.cubicTo(211, 201, 198, 294, 178, 331);
        p.lineTo(72, 331); p.cubicTo(49, 268, 42, 194, 69, 122); p.close();
        c.drawPath(p, paint);
        paint.setColor(Color.rgb(61, 34, 38));
        paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(5f); paint.setStrokeCap(Paint.Cap.ROUND);
        c.drawPath(curve(77, 90, 54, 164, 84, 252, 71, 313), paint);
        c.drawPath(curve(171, 72, 206, 161, 173, 242, 190, 312), paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawBody(Canvas c) {
        int cloth = outfitColor();
        Path torso = new Path();
        torso.moveTo(94, 209); torso.quadTo(125, 194, 156, 209);
        torso.cubicTo(196, 216, 217, 251, 224, 311);
        torso.lineTo(228, 488); torso.lineTo(22, 488); torso.lineTo(27, 311);
        torso.cubicTo(34, 251, 55, 216, 94, 209); torso.close();
        paint.setColor(cloth); c.drawPath(torso, paint);

        if (outfit == CharacterSpec.Outfit.TRADITIONAL || outfit == CharacterSpec.Outfit.INTIMACY) {
            paint.setColor(Color.rgb(193, 145, 71));
            paint.setStrokeWidth(4f); paint.setStyle(Paint.Style.STROKE);
            c.drawLine(68, 235, 178, 476, paint);
            c.drawLine(76, 243, 187, 476, paint);
            paint.setStyle(Paint.Style.FILL);
        } else if (outfit == CharacterSpec.Outfit.CASUAL) {
            paint.setColor(Color.rgb(207, 197, 181));
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(3f);
            c.drawLine(125, 224, 125, 278, paint);
            c.drawLine(145, 224, 145, 278, paint);
            paint.setStyle(Paint.Style.FILL);
        } else {
            paint.setColor(Color.rgb(99, 103, 121));
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(4f);
            c.drawLine(77, 222, 98, 292, paint);
            c.drawLine(174, 222, 151, 292, paint);
            paint.setStyle(Paint.Style.FILL);
        }

        // Natural, modest arms and hands.
        paint.setColor(skin);
        Path arms = new Path();
        arms.moveTo(50, 231); arms.cubicTo(25, 252, 30, 330, 42, 365);
        arms.lineTo(55, 366); arms.cubicTo(51, 321, 66, 272, 82, 251); arms.close();
        c.drawPath(arms, paint);
        Path arm2 = new Path();
        arm2.moveTo(200, 231); arm2.cubicTo(225, 252, 220, 330, 208, 365);
        arm2.lineTo(195, 366); arm2.cubicTo(199, 321, 184, 272, 168, 251); arm2.close();
        c.drawPath(arm2, paint);

        // Trousers/jeans and shoes.
        paint.setColor(outfit == CharacterSpec.Outfit.TRADITIONAL ? cloth : Color.rgb(51, 69, 96));
        c.drawRoundRect(new RectF(68, 385, 119, 481), 12, 12, paint);
        c.drawRoundRect(new RectF(131, 385, 182, 481), 12, 12, paint);
        paint.setColor(Color.rgb(244, 240, 232));
        c.drawRoundRect(new RectF(57, 472, 123, 496), 10, 10, paint);
        c.drawRoundRect(new RectF(127, 472, 193, 496), 10, 10, paint);
    }

    private void drawHead(Canvas c) {
        // Neck and face.
        paint.setColor(skin);
        c.drawRoundRect(new RectF(106, 174, 145, 228), 16, 16, paint);
        paint.setColor(skinShade);
        c.drawOval(new RectF(91, 180, 160, 215), paint);
        paint.setColor(skin);
        c.drawOval(new RectF(73, 55, 177, 194), paint);

        // Ears and delicate gold hoops.
        paint.setColor(skin);
        c.drawOval(new RectF(64, 112, 83, 145), paint);
        c.drawOval(new RectF(167, 112, 186, 145), paint);
        paint.setColor(gold); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2.5f);
        c.drawOval(new RectF(67, 129, 82, 151), paint);
        c.drawOval(new RectF(168, 129, 183, 151), paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawHairFront(Canvas c) {
        paint.setColor(hair);
        Path cap = new Path();
        cap.moveTo(67, 112); cap.cubicTo(53, 54, 83, 16, 126, 18);
        cap.cubicTo(178, 14, 198, 61, 181, 115);
        cap.cubicTo(166, 81, 154, 64, 124, 65);
        cap.cubicTo(101, 66, 88, 84, 67, 112); cap.close();
        c.drawPath(cap, paint);
        paint.setColor(Color.rgb(71, 42, 43));
        c.drawPath(curve(81, 58, 66, 91, 86, 111, 74, 139), stroke(4));
        c.drawPath(curve(161, 54, 187, 91, 163, 108, 178, 142), stroke(4));
    }

    private void drawDetails(Canvas c) {
        float blink = animator.getBlink();
        float eyeHeight = Math.max(1.2f, 8f * (1f - blink));
        paint.setColor(Color.rgb(255, 255, 255));
        c.drawOval(new RectF(91, 111 - eyeHeight / 2, 113, 111 + eyeHeight / 2), paint);
        c.drawOval(new RectF(137, 111 - eyeHeight / 2, 159, 111 + eyeHeight / 2), paint);
        if (blink < 0.88f) {
            paint.setColor(Color.rgb(48, 33, 34));
            c.drawOval(new RectF(98, 106, 108, 116), paint);
            c.drawOval(new RectF(144, 106, 154, 116), paint);
            paint.setColor(Color.WHITE);
            c.drawCircle(102, 108, 2.2f, paint); c.drawCircle(148, 108, 2.2f, paint);
        } else {
            paint.setColor(hair); paint.setStrokeWidth(2.5f); paint.setStyle(Paint.Style.STROKE);
            c.drawLine(91, 111, 113, 111, paint); c.drawLine(137, 111, 159, 111, paint);
            paint.setStyle(Paint.Style.FILL);
        }
        paint.setColor(hair); paint.setStrokeWidth(3f); paint.setStyle(Paint.Style.STROKE);
        c.drawArc(new RectF(90, 96, 115, 111), 190, 160, false, paint);
        c.drawArc(new RectF(136, 96, 161, 111), 190, 160, false, paint);
        paint.setStyle(Paint.Style.FILL);

        paint.setColor(skinShade); c.drawOval(new RectF(121, 118, 129, 143), paint);
        paint.setColor(Color.rgb(173, 83, 87));
        float mouth = animator.getMouth();
        if (mouth > 0.12f) c.drawOval(new RectF(111, 157, 139, 160 + 13 * mouth), paint);
        else {
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2.6f);
            c.drawArc(new RectF(108, 148, 142, 170), 15, 150, false, paint);
            paint.setStyle(Paint.Style.FILL);
        }
        paint.setColor(Color.rgb(119, 51, 56)); c.drawCircle(125, 83, 2.4f, paint);
        if (animator.getExpression() == CharacterAnimator.Expression.HAPPY) {
            paint.setColor(Color.rgb(222, 130, 123));
            c.drawOval(new RectF(79, 140, 99, 150), paint);
            c.drawOval(new RectF(151, 140, 171, 150), paint);
        }
        // Simple necklace.
        paint.setColor(gold); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2.3f);
        c.drawArc(new RectF(91, 204, 160, 257), 8, 164, false, paint);
        paint.setStyle(Paint.Style.FILL); c.drawCircle(125, 251, 3.2f, paint);
    }

    private Path curve(float x1, float y1, float x2, float y2, float x3, float y3, float x4, float y4) {
        Path p = new Path(); p.moveTo(x1, y1); p.cubicTo(x2, y2, x3, y3, x4, y4); return p;
    }

    private Paint stroke(float width) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.rgb(71, 42, 43)); p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(width); p.setStrokeCap(Paint.Cap.ROUND); return p;
    }
}
