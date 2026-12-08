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

package org.apache.pdfbox.jbig2;

import static org.junit.Assume.assumeTrue;

import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;

import org.junit.Assert;
import org.junit.Test;

public class JBIG2ImageReaderTest
{

    /**
     * PDFBOX-6401: the page bitmap is the image read() returns, a set bit black.
     */
    @Test
    public void testReadBitmap() throws IOException
    {
        try (ImageInputStream imageInputStream = ImageIO.createImageInputStream(
                getClass().getResourceAsStream("/images/20123110001.jb2")))
        {
            JBIG2ImageReader imageReader = new JBIG2ImageReader(new JBIG2ImageReaderSpi());
            imageReader.setInput(imageInputStream);
            Bitmap bitmap = imageReader.readBitmap(0);
            BufferedImage image = imageReader.read(0);
            Assert.assertEquals(image.getWidth(), bitmap.getWidth());
            Assert.assertEquals(image.getHeight(), bitmap.getHeight());
            int black = 0;
            for (int y = 0; y < bitmap.getHeight(); y++)
            {
                for (int x = 0; x < bitmap.getWidth(); x++)
                {
                    boolean set = (bitmap.getByteArray()[y * bitmap.getRowStride() + (x >> 3)] & (0x80 >> (x & 7))) != 0;
                    Assert.assertEquals("at " + x + "," + y, set, (image.getRGB(x, y) & 0xFFFFFF) == 0);
                    black += set ? 1 : 0;
                }
            }
            Assert.assertTrue(black > 0);
        }
    }

    @Test
    public void testGetDefaultReadParams() throws Exception
    {
        ImageReader reader = new JBIG2ImageReader(new JBIG2ImageReaderSpi());
        ImageReadParam param = reader.getDefaultReadParam();
        Assert.assertNotNull(param);

        Assert.assertNull(param.getSourceRegion());
        Assert.assertNull(param.getSourceRenderSize());

        Assert.assertEquals(1, param.getSourceXSubsampling());
        Assert.assertEquals(1, param.getSourceYSubsampling());
        Assert.assertEquals(0, param.getSubsamplingXOffset());
        Assert.assertEquals(0, param.getSubsamplingYOffset());
    }

    @Test
    public void testRead() throws IOException
    {

        int imageIndex = 0;

        final File inputFile = new File("target/images/042_1.jb2");
        // skip test if input stream isn't available
        assumeTrue(inputFile.exists());

        InputStream inputStream = new FileInputStream(inputFile);

        ImageInputStream imageInputStream = new MemoryCacheImageInputStream(inputStream);

        JBIG2ImageReader imageReader = new JBIG2ImageReader(new JBIG2ImageReaderSpi());
        imageReader.setInput(imageInputStream);

        // long timeStamp = System.currentTimeMillis();
        BufferedImage bufferedImage = imageReader.read(imageIndex,
                imageReader.getDefaultReadParam());
        // long duration = System.currentTimeMillis() - timeStamp;
        // System.out.println(filepath + " decoding took " + duration + " ms");

        Assert.assertNotNull(bufferedImage);
    }

    @Test
    public void testReadRaster() throws IOException
    {

        int imageIndex = 0;

        final File inputFile = new File("target/images/042_1.jb2");
        // skip test if input stream isn't available
        assumeTrue(inputFile.exists());

        InputStream inputStream = new FileInputStream(inputFile);

        ImageInputStream imageInputStream = new MemoryCacheImageInputStream(inputStream);

        JBIG2ImageReader imageReader = new JBIG2ImageReader(new JBIG2ImageReaderSpi());
        imageReader.setInput(imageInputStream);
        Raster raster = imageReader.readRaster(imageIndex, imageReader.getDefaultReadParam());

        Assert.assertNotNull(raster);
    }

    @Test
    public void testReadImageReadParamNull() throws IOException
    {

        int imageIndex = 0;

        final File inputFile = new File("target/images/042_1.jb2");
        // skip test if input stream isn't available
        assumeTrue(inputFile.exists());

        InputStream inputStream = new FileInputStream(inputFile);

        ImageInputStream imageInputStream = new MemoryCacheImageInputStream(inputStream);
        JBIG2ImageReader imageReader = new JBIG2ImageReader(new JBIG2ImageReaderSpi());
        imageReader.setInput(imageInputStream);
        BufferedImage bufferedImage = imageReader.read(imageIndex, null);

        Assert.assertNotNull(bufferedImage);
    }

    @Test
    public void testReadRasterImageReadParamNull() throws IOException
    {

        int imageIndex = 0;

        final File inputFile = new File("target/images/042_1.jb2");
        // skip test if input stream isn't available
        assumeTrue(inputFile.exists());

        InputStream inputStream = new FileInputStream(inputFile);

        ImageInputStream imageInputStream = new MemoryCacheImageInputStream(inputStream);
        JBIG2ImageReader imageReader = new JBIG2ImageReader(new JBIG2ImageReaderSpi());
        imageReader.setInput(imageInputStream);
        Raster raster = imageReader.readRaster(imageIndex, null);

        Assert.assertNotNull(raster);
    }

    @Test
    public void testGetNumImages() throws IOException
    {
        String filepath = "/images/002.jb2";

        InputStream inputStream = getClass().getResourceAsStream(filepath);
        ImageInputStream imageInputStream = new MemoryCacheImageInputStream(inputStream);
        JBIG2ImageReader imageReader = new JBIG2ImageReader(new JBIG2ImageReaderSpi());
        imageReader.setInput(imageInputStream);
        int numImages = imageReader.getNumImages(true);
        Assert.assertEquals(17, numImages);
    }

    @Test
    public void testCanReadRaster() throws IOException
    {
        JBIG2ImageReader imageReader = new JBIG2ImageReader(new JBIG2ImageReaderSpi());
        Assert.assertTrue(imageReader.canReadRaster());
    }

}
