package com.dailyprophet.infrastructure.rss;

import com.rometools.rome.feed.synd.SyndContent;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.FeedException;
import com.rometools.rome.io.SyndFeedInput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.xml.sax.InputSource;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Usa la libreria ROME per effettuare il parsing di feed RSS/Atom
 * e normalizza le entry in {@link NormalizedFeedEntry}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RomeFeedClient {

    private final FeedXmlFetcher fetcher;

    /**
     * Scarica e parsa il feed, restituendo la lista delle entry normalizzate.
     *
     * @param feedUrl URL del feed da processare
     * @return lista di entry normalizzate (mai null, può essere vuota)
     */
    public List<NormalizedFeedEntry> parseEntries(String feedUrl) {
        try (InputStream stream = fetcher.fetch(feedUrl)) {
            SyndFeedInput input = new SyndFeedInput();
            // Needed for feeds that include a DOCTYPE declaration;
            // safe here because we control the source URLs.
            input.setAllowDoctypes(true);
            SyndFeed feed = input.build(new InputSource(stream));
            log.debug("Parsed feed '{}' — {} entries", feed.getTitle(), feed.getEntries().size());
            return feed.getEntries().stream()
                    .map(this::toNormalizedEntry)
                    .collect(Collectors.toList());
        } catch (FeedException e) {
            throw new FeedFetchException(rootMessage("Parse error", feedUrl, e), e);
        } catch (IOException e) {
            throw new FeedFetchException(rootMessage("IO error", feedUrl, e), e);
        } catch (IllegalArgumentException e) {
            // ROME throws this when it cannot recognise the feed type
            // (e.g. server returned HTML instead of XML, or unknown feed format)
            throw new FeedFetchException(rootMessage("Unrecognised feed format", feedUrl, e), e);
        } catch (Exception e) {
            // Catch-all for any other unchecked exception from ROME / jdom2 internals
            throw new FeedFetchException(rootMessage("Unexpected error", feedUrl, e), e);
        }
    }

    private static String rootMessage(String prefix, String feedUrl, Exception e) {
        // Walk to the deepest cause for the most useful message
        Throwable root = e;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        String cause = root.getMessage() != null ? root.getMessage() : root.getClass().getSimpleName();
        return prefix + " [" + feedUrl + "]: " + cause;
    }

    private NormalizedFeedEntry toNormalizedEntry(SyndEntry entry) {
        String url = entry.getLink();
        if (url == null || url.isBlank()) {
            url = entry.getUri();
        }

        String summary = null;
        if (entry.getDescription() != null) {
            summary = stripHtml(entry.getDescription().getValue());
        } else if (entry.getContents() != null && !entry.getContents().isEmpty()) {
            SyndContent content = entry.getContents().get(0);
            summary = stripHtml(content.getValue());
        }

        return NormalizedFeedEntry.builder()
                .guid(entry.getUri())
                .articleUrl(url)
                .title(entry.getTitle() != null ? entry.getTitle().trim() : "")
                .summary(summary)
                .language(null)
                .publishedAt(toLocalDateTime(entry.getPublishedDate() != null
                        ? entry.getPublishedDate()
                        : entry.getUpdatedDate()))
                .build();
    }

    private LocalDateTime toLocalDateTime(Date date) {
        if (date == null) return null;
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    private String stripHtml(String html) {
        if (html == null) return null;
        return html.replaceAll("<[^>]*>", "").trim();
    }
}
