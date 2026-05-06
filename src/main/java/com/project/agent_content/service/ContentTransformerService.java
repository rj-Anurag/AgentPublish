package com.project.agent_content.service;

import com.project.agent_content.model.entity.Content;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.commonmark.renderer.text.TextContentRenderer;
import org.springframework.stereotype.Service;

/**
 * Transforms canonical Markdown content into platform-specific formats.
 *
 * <ul>
 *   <li><strong>Markdown</strong> — used by Dev.to, Hashnode (pass-through)</li>
 *   <li><strong>HTML</strong> — used by Medium</li>
 *   <li><strong>Plain text</strong> — used by LinkedIn, X/Twitter</li>
 * </ul>
 */
@Service
public class ContentTransformerService {

    private final Parser markdownParser = Parser.builder().build();
    private final HtmlRenderer htmlRenderer = HtmlRenderer.builder().build();
    private final TextContentRenderer textRenderer = TextContentRenderer.builder().build();

    /**
     * Convert Markdown to HTML.
     */
    public String toHtml(String markdown) {
        Node document = markdownParser.parse(markdown);
        return htmlRenderer.render(document);
    }

    /**
     * Convert Markdown to plain text (strips all formatting).
     */
    public String toPlainText(String markdown) {
        Node document = markdownParser.parse(markdown);
        return textRenderer.render(document);
    }

    /**
     * Extract first N characters of plain text as an excerpt.
     */
    public String extractExcerpt(String markdown, int maxLength) {
        String plainText = toPlainText(markdown).trim();
        if (plainText.length() <= maxLength) {
            return plainText;
        }
        // Cut at last word boundary
        int cutoff = plainText.lastIndexOf(' ', maxLength);
        if (cutoff < 0) cutoff = maxLength;
        return plainText.substring(0, cutoff) + "…";
    }

    /**
     * Generate a URL-safe slug from a title.
     */
    public String generateSlug(String title) {
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }
}
