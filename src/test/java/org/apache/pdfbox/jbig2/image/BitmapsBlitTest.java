/**
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.pdfbox.jbig2.image;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assume.assumeTrue;

import java.awt.Rectangle;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Random;

import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;

import org.apache.pdfbox.jbig2.Bitmap;
import org.apache.pdfbox.jbig2.JBIG2DocumentFacade;
import org.apache.pdfbox.jbig2.err.JBIG2Exception;
import org.apache.pdfbox.jbig2.util.CombinationOperator;
import org.junit.Test;

public class BitmapsBlitTest
{

    @Test
    public void testCompleteBitmapTransfer() throws IOException, JBIG2Exception
    {

        final File inputFile = new File("target/images/042_1.jb2");
        // skip test if input stream isn't available
        assumeTrue(inputFile.exists());

        final InputStream inputStream = new FileInputStream(inputFile);

        ImageInputStream iis = new MemoryCacheImageInputStream(inputStream);

        final JBIG2DocumentFacade doc = new JBIG2DocumentFacade(iis);

        final Bitmap src = doc.getPageBitmap(1);
        final Bitmap dst = new Bitmap(src.getWidth(), src.getHeight());
        Bitmaps.blit(src, dst, 0, 0, CombinationOperator.REPLACE);

        assertEquals(src, dst);
    }

    @Test
    public void test() throws IOException, JBIG2Exception
    {

        final File inputFile = new File("target/images/042_1.jb2");
        // skip test if input stream isn't available
        assumeTrue(inputFile.exists());

        final InputStream inputStream = new FileInputStream(inputFile);

        ImageInputStream iis = new MemoryCacheImageInputStream(inputStream);

        final JBIG2DocumentFacade doc = new JBIG2DocumentFacade(iis);

        final Bitmap dst = doc.getPageBitmap(1);

        final Rectangle roi = new Rectangle(100, 100, 100, 100);
        final Bitmap src = new Bitmap(roi.width, roi.height);
        Bitmaps.blit(src, dst, roi.x, roi.y, CombinationOperator.REPLACE);

        final Bitmap dstRegionBitmap = Bitmaps.extract(roi, dst);

        assertEquals(src, dstRegionBitmap);
    }


    /**
     * PDFBOX-6403: blit() matches the pixel by pixel reference for every combination operator, at every bit offset,
     * overlapping each edge of the destination or not at all, whatever the padding bits of either bitmap hold.
     */
    @Test
    public void blitMatchesPixelByPixel()
    {
        Random random = new Random(6156);
        for (int run = 0; run < 20000; run++)
        {
            Bitmap src = randomBitmap(random, 1 + random.nextInt(40), 1 + random.nextInt(6));
            Bitmap dst = randomBitmap(random, 1 + random.nextInt(48), 1 + random.nextInt(8));
            int x = random.nextInt(dst.getWidth() + src.getWidth() + 16) - src.getWidth() - 8;
            int y = random.nextInt(dst.getHeight() + src.getHeight() + 4) - src.getHeight() - 2;
            CombinationOperator op = CombinationOperator.values()[random.nextInt(5)];

            Bitmap expected = copy(dst);
            Bitmaps.blitByPixel(src, expected, x, y, op);
            Bitmaps.blit(src, dst, x, y, op);
            assertArrayEquals(op + " " + src.getWidth() + "x" + src.getHeight() + " onto " + dst.getWidth() + "x"
                    + dst.getHeight() + " at " + x + "," + y, expected.getByteArray(), dst.getByteArray());
        }
    }

    /**
     * PDFBOX-6403: clipped at a negative, byte-aligned x, the old unshifted path skipped -x bytes of the source
     * rather than -x pixels, and drew nothing here.
     */
    @Test
    public void blitClipsANegativeAlignedX()
    {
        Bitmap src = new Bitmap(32, 1);
        System.arraycopy(new byte[] { 0x11, 0x22, 0x33, 0x44 }, 0, src.getByteArray(), 0, 4);
        Bitmap dst = new Bitmap(16, 1);
        Bitmaps.blit(src, dst, -8, 0, CombinationOperator.OR);
        assertArrayEquals(new byte[] { 0x22, 0x33 }, dst.getByteArray());
    }

    private static Bitmap randomBitmap(Random random, int width, int height)
    {
        Bitmap bitmap = new Bitmap(width, height);
        random.nextBytes(bitmap.getByteArray());
        return bitmap;
    }

    private static Bitmap copy(Bitmap bitmap)
    {
        Bitmap copy = new Bitmap(bitmap.getWidth(), bitmap.getHeight());
        System.arraycopy(bitmap.getByteArray(), 0, copy.getByteArray(), 0, bitmap.getByteArray().length);
        return copy;
    }
}
