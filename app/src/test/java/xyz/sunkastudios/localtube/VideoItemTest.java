package xyz.sunkastudios.localtube;

import com.google.gson.Gson;
import org.junit.Test;

import static org.junit.Assert.*;

public class VideoItemTest {

    private final Gson gson = new Gson();

    @Test
    public void testDurationStringDirectGetterSetter() {
        VideoItem item = new VideoItem();
        item.setDurationString("12:34");
        assertEquals("12:34", item.getDurationString());
    }

    @Test
    public void testDurationFallbackFormatting() {
        VideoItem item = new VideoItem();
        item.setDuration(45.0);
        assertEquals("0:45", item.getDurationString());

        item.setDuration(125.0);
        assertEquals("2:05", item.getDurationString());

        item.setDuration(3665.0);
        assertEquals("1:01:05", item.getDurationString());
    }

    @Test
    public void testDurationEmptyWhenNoneProvided() {
        VideoItem item = new VideoItem();
        assertEquals("", item.getDurationString());
    }

    @Test
    public void testDurationStringTakesPrecedenceOverDuration() {
        VideoItem item = new VideoItem();
        item.setDurationString("10:00");
        item.setDuration(300.0); // 5:00
        assertEquals("10:00", item.getDurationString());
    }

    @Test
    public void testGsonDeserializationWithDurationString() {
        String json = "{\"id\":\"abc12345678\",\"title\":\"Sample Video\",\"duration_string\":\"4:20\"}";
        VideoItem item = gson.fromJson(json, VideoItem.class);
        assertNotNull(item);
        assertEquals("Sample Video", item.getTitle());
        assertEquals("4:20", item.getDurationString());
    }

    @Test
    public void testGsonDeserializationWithDurationSecondsFallback() {
        String json = "{\"id\":\"abc12345678\",\"title\":\"Sample Video\",\"duration\":150}";
        VideoItem item = gson.fromJson(json, VideoItem.class);
        assertNotNull(item);
        assertEquals("Sample Video", item.getTitle());
        assertEquals("2:30", item.getDurationString());
    }

    @Test
    public void testGsonDeserializationWithCamelCaseViewCount() {
        String json = "{\"id\":\"abc12345678\",\"title\":\"Sample Video\",\"viewCount\":123456}";
        VideoItem item = gson.fromJson(json, VideoItem.class);
        assertNotNull(item);
        assertEquals(Long.valueOf(123456L), item.getViewCount());
    }

    @Test
    public void testGsonDeserializationWithSelectedYtDlpMetadata() {
        String json = "{\"id\":\"abc12345678\",\"title\":\"Sample Video\","
                + "\"uploader\":\"Sample Channel\",\"url\":\"https://www.youtube.com/watch?v=abc12345678\","
                + "\"duration\":150,\"view_count\":123456,\"thumbnails\":[{\"url\":\"https://example.com/thumb.jpg\"}]}";
        VideoItem item = gson.fromJson(json, VideoItem.class);
        assertNotNull(item);
        assertEquals("Sample Channel", item.getUploader());
        assertEquals("https://www.youtube.com/watch?v=abc12345678", item.getUrl());
        assertEquals("2:30", item.getDurationString());
        assertEquals(Long.valueOf(123456L), item.getViewCount());
        assertEquals("https://example.com/thumb.jpg", item.getYoutubeThumbnail());
    }
}
