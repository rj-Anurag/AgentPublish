import type { PlatformType } from '../store/useAppStore';

export type PlatformCredentialMode = 'API Key' | 'OAuth 2.0' | 'Webhook' | 'Application Password' | 'Admin API Key';

export type PlatformInfo = {
  id: PlatformType;
  name: string;
  mark: string;
  type: PlatformCredentialMode;
  desc: string;
  accent: 'agave' | 'gold' | 'clay';
  guide: string[];
  docsUrl?: string;
};

export const platformsInfo: PlatformInfo[] = [
  { id: 'DEVTO', name: 'Dev.to', mark: 'DEV', type: 'API Key', desc: 'Publish native markdown articles directly to Dev.to.', accent: 'agave', docsUrl: 'https://dev.to/settings/extensions', guide: ['Open Dev.to Settings > Extensions.', 'Generate an API key.', 'Paste the key here. Markdown and up to 4 tags are supported.'] },
  { id: 'HASHNODE', name: 'Hashnode', mark: 'H', type: 'API Key', desc: 'Sync posts to a Hashnode publication through GraphQL.', accent: 'agave', docsUrl: 'https://hashnode.com/settings/developer', guide: ['Open Hashnode Developer settings.', 'Create a Personal Access Token.', 'Copy your publication ID from the blog dashboard and paste both values.'] },
  { id: 'LINKEDIN', name: 'LinkedIn', mark: 'in', type: 'OAuth 2.0', desc: 'Share launch notes and canonical links with a professional network.', accent: 'gold', docsUrl: 'https://www.linkedin.com/developers/', guide: ['Use OAuth authorization for production.', 'Grant posting/member profile permissions.', 'Manual access token entry is available for development testing.'] },
  { id: 'TWITTER', name: 'X / Twitter', mark: 'X', type: 'OAuth 2.0', desc: 'Create concise launch posts from the master article.', accent: 'clay', docsUrl: 'https://developer.x.com/', guide: ['Create an X developer app.', 'Generate an OAuth access token with tweet write permissions.', 'Paste the token here for development testing.'] },
  { id: 'MEDIUM', name: 'Medium', mark: 'M', type: 'OAuth 2.0', desc: 'Create public, draft, or unlisted Medium posts with canonical URLs.', accent: 'gold', docsUrl: 'https://github.com/Medium/medium-api-docs', guide: ['Create or obtain a Medium integration token.', 'Optionally add a publication ID.', 'Posts are sent as Markdown with canonical URL support.'] },
  { id: 'SUBSTACK', name: 'Substack', mark: 'S', type: 'Webhook', desc: 'Route content to a Substack handoff webhook or automation bridge.', accent: 'clay', guide: ['Create a secure webhook in Zapier, Make, or your own bridge.', 'Paste the webhook URL.', 'Optional: add a shared secret so Openflux signs the handoff payload.'] },
  { id: 'WORDPRESS', name: 'WordPress', mark: 'W', type: 'Application Password', desc: 'Publish posts through the WordPress REST API.', accent: 'agave', docsUrl: 'https://wordpress.org/documentation/article/application-passwords/', guide: ['Open WordPress user profile settings.', 'Create an Application Password.', 'Paste site URL, username, and application password.'] },
  { id: 'GHOST', name: 'Ghost', mark: 'G', type: 'Admin API Key', desc: 'Create Ghost posts through the Admin Content API.', accent: 'gold', docsUrl: 'https://ghost.org/docs/admin-api/', guide: ['Open Ghost Admin > Integrations.', 'Create a custom integration.', 'Paste the Admin API key in id:secret format and your site URL.'] },
];

export const platformIds = platformsInfo.map((platform) => platform.id);

export const getPlatformInfo = (id: PlatformType) => platformsInfo.find((platform) => platform.id === id);
