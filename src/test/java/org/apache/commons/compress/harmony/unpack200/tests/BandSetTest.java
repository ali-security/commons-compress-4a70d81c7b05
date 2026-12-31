/*
 *  Licensed to the Apache Software Foundation (ASF) under one or more
 *  contributor license agreements.  See the NOTICE file distributed with
 *  this work for additional information regarding copyright ownership.
 *  The ASF licenses this file to You under the Apache License, Version 2.0
 *  (the "License"); you may not use this file except in compliance with
 *  the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.apache.commons.compress.harmony.unpack200.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import org.apache.commons.compress.harmony.pack200.BHSDCodec;
import org.apache.commons.compress.harmony.pack200.Codec;
import org.apache.commons.compress.harmony.pack200.Pack200Exception;
import org.apache.commons.compress.harmony.unpack200.BandSet;
import org.apache.commons.compress.harmony.unpack200.Segment;
import org.apache.commons.compress.harmony.unpack200.SegmentHeader;
import org.apache.commons.compress.harmony.unpack200.bytecode.CPUTF8;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

public class BandSetTest {

    public class MockSegment extends Segment {

        @Override
        public SegmentHeader getSegmentHeader() {
            return new SegmentHeader(this);
        }
    }

    public class MockBandSet extends BandSet {

        public MockBandSet(final Segment segment) {
            super(segment);
        }

        @Override
        public CPUTF8[][] parseCPSignatureReferences(final String name, final InputStream in, final BHSDCodec codec,
                final int[] counts) throws IOException, Pack200Exception {
            return super.parseCPSignatureReferences(name, in, codec, counts);
        }

        @Override
        public void read(final InputStream inputStream) throws IOException,
                Pack200Exception {
        }

        @Override
        public void unpack() throws IOException, Pack200Exception {
        }

    }

    private final MockBandSet bandSet = new MockBandSet(new MockSegment());

    @Test
    public void testDecodeBandInt() throws IOException, Pack200Exception {
        final BHSDCodec codec = Codec.BYTE1;
        final byte[] bytes = { (byte) 3, (byte) 56, (byte) 122, (byte) 78 };
        final InputStream in = new ByteArrayInputStream(bytes);
        final int[] ints = bandSet.decodeBandInt("Test Band", in, codec, 4);
        for (int i = 0; i < ints.length; i++) {
            assertEquals(ints[i], bytes[i], "Wrong value in position " + i);
        }
    }

    @Test
    public void testDecodeBandIntRejectsNegativeCount() {
        final BHSDCodec codec = Codec.BYTE1;
        // A per-element count decoded from a signed band can be negative. It must be rejected the
        // same way the scalar decodeBandInt(..., int) overload rejects count < 0, instead of
        // reaching new int[]/new long[]/new String[] and surfacing a NegativeArraySizeException.
        assertThrows(Pack200Exception.class,
                () -> bandSet.decodeBandInt("Test", new ByteArrayInputStream(new byte[0]), codec, new int[] { -1, 1 }));
        assertThrows(Pack200Exception.class,
                () -> bandSet.parseFlags("Test", new ByteArrayInputStream(new byte[0]), new int[] { -1, 1 }, codec, false));
        assertThrows(Pack200Exception.class,
                () -> bandSet.parseReferences("Test", new ByteArrayInputStream(new byte[0]), codec, new int[] { -1, 1 }, new String[] { "a" }));
    }

    @Test
    public void testDecodeBandIntRejectsOverflowingCounts() {
        final BHSDCodec codec = Codec.BYTE1;
        // Counts whose int sum wraps around to 0 must be rejected before anything is decoded, instead of
        // decoding nothing and then allocating an array of 1 << 30 elements for a single entry.
        final int[][] countsArrays = { { 1 << 30, 1 << 30, 1 << 30, 1 << 30 }, { 1 << 30, -(1 << 30) },
            { Integer.MAX_VALUE, 1 } };
        for (final int[] counts : countsArrays) {
            assertThrows(Pack200Exception.class,
                    () -> bandSet.decodeBandInt("Test", new ByteArrayInputStream(new byte[0]), codec, counts));
            assertThrows(Pack200Exception.class,
                    () -> bandSet.parseFlags("Test", new ByteArrayInputStream(new byte[0]), counts, codec, false));
            assertThrows(Pack200Exception.class,
                    () -> bandSet.parseFlags("Test", new ByteArrayInputStream(new byte[0]), counts, codec, codec));
            assertThrows(Pack200Exception.class,
                    () -> bandSet.parseReferences("Test", new ByteArrayInputStream(new byte[0]), codec, counts, new String[] { "a" }));
            assertThrows(Pack200Exception.class,
                    () -> bandSet.parseCPUTF8References("Test", new ByteArrayInputStream(new byte[0]), codec, counts));
            assertThrows(Pack200Exception.class,
                    () -> bandSet.parseCPSignatureReferences("Test", new ByteArrayInputStream(new byte[0]), codec, counts));
        }
    }

    @Test
    public void testParseCPUTF8AndSignatureReferencesRejectNegativeCount() {
        final BHSDCodec codec = Codec.BYTE1;
        // The int[] overloads of parseCPUTF8References and parseCPSignatureReferences size each sub-array straight
        // from a per-entry count. A count decoded through a signed band can be negative, so it must be rejected
        // here the same way decodeBandInt/parseFlags/parseReferences reject it, instead of reaching new CPUTF8[-1]
        // and surfacing a NegativeArraySizeException that escapes the declared Pack200Exception contract.
        assertThrows(Pack200Exception.class,
                () -> bandSet.parseCPUTF8References("Test", new ByteArrayInputStream(new byte[0]), codec, new int[] { -1, 1 }));
        assertThrows(Pack200Exception.class,
                () -> bandSet.parseCPSignatureReferences("Test", new ByteArrayInputStream(new byte[0]), codec, new int[] { -1, 1 }));
    }

    @Test
    @Disabled("TODO: Implement")
    public void testParseFlags1() {

    }

    @Test
    @Disabled("TODO: Implement")
    public void testParseFlags2() {

    }

    @Test
    @Disabled("TODO: Implement")
    public void testParseFlags3() {

    }

    @Test
    @Disabled("TODO: Implement")
    public void testParseReferences1() {

    }

    @Test
    @Disabled("TODO: Implement")
    public void testParseReferences2() {

    }

}
