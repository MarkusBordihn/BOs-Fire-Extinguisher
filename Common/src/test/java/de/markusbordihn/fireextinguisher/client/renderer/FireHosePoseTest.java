/*
 * Copyright 2026 Markus Bordihn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
 * NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package de.markusbordihn.fireextinguisher.client.renderer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FireHosePoseTest {

  private static final float TOLERANCE = 0.001F;

  @Test
  @DisplayName("Arm angles point the arm in the aimed direction for every view direction")
  void modelPartAnglesKeepTheRotation() {
    for (int yaw = -75; yaw <= 75; yaw += 15) {
      for (int pitch = -90; pitch <= 90; pitch += 15) {
        Quaternionf rotation =
            new Quaternionf()
                .rotationY((float) Math.toRadians(yaw))
                .rotateX((float) Math.toRadians(pitch))
                .rotateY(-0.45F)
                .rotateX(-0.8F);
        Vector3f angles = FireHosePose.getModelPartAngles(rotation);
        Vector3f expectedDirection = new Vector3f(0, 1, 0).rotate(rotation);
        Vector3f direction =
            new Vector3f(0, 1, 0)
                .rotate(new Quaternionf().rotationZYX(angles.z, angles.y, angles.x));
        assertEquals(
            0,
            expectedDirection.distance(direction),
            TOLERANCE,
            "yaw " + yaw + ", pitch " + pitch);
      }
    }
  }
}
