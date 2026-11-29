package com.redondoguibi.raydiance.client.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class ShadowCastersTest {
    private static final float EXTENT = 48, NEAR = .1f, FAR = 256;

    private static Matrix4f light(float angle) {
        float x = -(float) Math.sin(angle), y = (float) Math.cos(angle);
        return new Matrix4f().lookAt(x * 128, y * 128, 0, 0, 0, 0, 0, 0, 1);
    }

    /** True when some point of the section cube lands inside the orthographic shadow box. */
    private static boolean cubeTouchesBox(Matrix4f view, Vector3f center) {
        Vector3f p = new Vector3f();
        // Dense sampling of the cube surface and interior is enough to catch any overlap at this scale.
        for (int i = 0; i <= 8; i++) for (int j = 0; j <= 8; j++) for (int k = 0; k <= 8; k++) {
            view.transformPosition(p.set(center.x - 8 + i * 2, center.y - 8 + j * 2, center.z - 8 + k * 2));
            if (Math.abs(p.x) <= EXTENT && Math.abs(p.y) <= EXTENT && p.z <= -NEAR && p.z >= -FAR) return true;
        }
        return false;
    }

    @Test void keepsEverySectionThatCanReachTheMap() {
        Random random = new Random(0x5EED);
        for (int sample = 0; sample < 4000; sample++) {
            Matrix4f view = light((random.nextFloat() - .5f) * 2.6f);
            Vector3f center = new Vector3f((random.nextFloat() - .5f) * 200, (random.nextFloat() - .5f) * 200,
                    (random.nextFloat() - .5f) * 200);
            if (cubeTouchesBox(view, center))
                assertTrue(ShadowCasters.inLightBox(view, center.x, center.y, center.z, EXTENT, NEAR, FAR), center::toString);
        }
    }

    @Test void dropsSectionsBesideTheMap() {
        Matrix4f noon = light(0);
        assertTrue(ShadowCasters.inLightBox(noon, 0, 0, 0, EXTENT, NEAR, FAR));
        assertTrue(ShadowCasters.inLightBox(noon, 60, -20, 0, EXTENT, NEAR, FAR));
        // Still inside the 80-block caster radius, but more than a section away from the 48-block box.
        assertFalse(ShadowCasters.inLightBox(noon, 72, 0, 0, EXTENT, NEAR, FAR));
        assertFalse(ShadowCasters.inLightBox(noon, 0, 0, -72, EXTENT, NEAR, FAR));
        assertFalse(ShadowCasters.inLightBox(noon, 70, 0, 30, EXTENT, NEAR, FAR));
        // A diagonal neighbour 78 blocks away still overlaps the square map, so it stays.
        assertTrue(ShadowCasters.inLightBox(noon, 55, 0, 55, EXTENT, NEAR, FAR));
    }

    @Test void boundaryIsTheBoxPlusTheSectionRadius() {
        Matrix4f view = light(.7f);
        Matrix4f inverse = new Matrix4f(view).invert();
        float reach = EXTENT + ShadowCasters.SECTION_RADIUS;
        Vector3f inside = inverse.transformPosition(new Vector3f(reach - .01f, 0, -128));
        Vector3f outside = inverse.transformPosition(new Vector3f(reach + .01f, 0, -128));
        assertTrue(ShadowCasters.inLightBox(view, inside.x, inside.y, inside.z, EXTENT, NEAR, FAR));
        assertFalse(ShadowCasters.inLightBox(view, outside.x, outside.y, outside.z, EXTENT, NEAR, FAR));
    }
}
