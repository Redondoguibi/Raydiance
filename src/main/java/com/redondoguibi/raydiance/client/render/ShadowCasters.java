package com.redondoguibi.raydiance.client.render;

import org.joml.Matrix4fc;

/**
 * Which terrain sections can write into the near sun shadow map. Pure math (JOML only), so it is unit tested
 * without a game or GL context.
 *
 * <p>The map is an orthographic box in light view space: {@code x, y} in [-extent, extent] and depth in
 * [near, far] along -Z. A section whose bounding sphere lies entirely outside that box cannot rasterize a single
 * texel of the map, so drawing it only costs vertex work. The sphere covers the 16-block cube plus a small margin
 * for block models that reach slightly past their section.</p>
 */
final class ShadowCasters {
    /** Radius of a 16-block section cube around its center (8 * sqrt(3)) plus two blocks of model overhang. */
    static final float SECTION_RADIUS = 8f * (float) Math.sqrt(3) + 2f;

    private ShadowCasters() {}

    /**
     * @param lightView camera-relative world space to light view
     * @param x section center minus camera, in blocks
     * @return whether the section may cover part of the shadow map
     */
    static boolean inLightBox(Matrix4fc lightView, float x, float y, float z, float extent, float near, float far) {
        // Affine transform of the center: the view is rigid, so the radius is unchanged.
        float lx = lightView.m00() * x + lightView.m10() * y + lightView.m20() * z + lightView.m30();
        float ly = lightView.m01() * x + lightView.m11() * y + lightView.m21() * z + lightView.m31();
        float lz = lightView.m02() * x + lightView.m12() * y + lightView.m22() * z + lightView.m32();
        float reach = extent + SECTION_RADIUS;
        return Math.abs(lx) <= reach && Math.abs(ly) <= reach
                && lz <= -near + SECTION_RADIUS && lz >= -far - SECTION_RADIUS;
    }
}
