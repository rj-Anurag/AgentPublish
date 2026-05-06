import { useRef, useState } from 'react';
import { AnimatedLayout } from '../components/layout/AnimatedLayout';
import { GlassCard } from '../components/ui/GlassCard';
import { NeonButton } from '../components/ui/NeonButton';
import ReactMarkdown from 'react-markdown';
import { Hash, Image as ImageIcon, Link as LinkIcon, Send, Sparkles } from 'lucide-react';
import { useAppStore } from '../store/useAppStore';
import type { PlatformType } from '../store/useAppStore';
import { api } from '../lib/api';
import { cn } from '../lib/utils';
import { platformIds, getPlatformInfo } from '../lib/platforms';

export function CreatePost() {
  const [content, setContent] = useState('# Title Here\n\nWrite your content...');
  const [title, setTitle] = useState('');
  const { connectedPlatforms } = useAppStore();
  const [selectedPlatforms, setSelectedPlatforms] = useState<PlatformType[]>([]);
  const [isPublishing, setIsPublishing] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);
  const hashtagSuggestions = ['#AI', '#ContentStrategy', '#DeveloperTools', '#Automation', '#Publishing', '#OpenSource'];

  const togglePlatform = (p: PlatformType) => {
    if (selectedPlatforms.includes(p)) setSelectedPlatforms(selectedPlatforms.filter((x) => x !== p));
    else setSelectedPlatforms([...selectedPlatforms, p]);
  };

  const handlePublish = async () => {
    if (!title || !content || selectedPlatforms.length === 0) {
      alert('Please provide a title, content, and select at least one platform.');
      return;
    }

    setIsPublishing(true);
    try {
      const contentRecord = await api.createContent(title, content, []);
      const publishJob = await api.publish(contentRecord.id, selectedPlatforms);

      console.log('Publish Job Dispatched:', publishJob);
      alert('Content successfully dispatched to platforms!');
      setContent('');
      setTitle('');
      setSelectedPlatforms([]);
    } catch (e) {
      console.error(e);
      alert('Failed to publish content. Check console for details.');
    } finally {
      setIsPublishing(false);
    }
  };

  const insertText = (text: string) => {
    setContent((current) => `${current}${current.endsWith('\n') ? '' : '\n'}${text}`);
  };

  const handleImageUpload = async (file: File | undefined) => {
    if (!file) return;
    try {
      const uploaded = await api.uploadImage(file);
      insertText(`![${file.name}](${uploaded.url})`);
    } catch (e) {
      console.error(e);
      alert(e instanceof Error ? e.message : 'Image upload failed.');
    }
  };

  return (
    <AnimatedLayout>
      <div className="mb-6 flex flex-col justify-between gap-5 lg:flex-row lg:items-end">
        <div>
          <p className="text-xs font-black uppercase tracking-[0.32em] text-agave-100">Content Creation Preview</p>
          <h1 className="mt-3 text-5xl font-black tracking-tight text-stone-50">Create Post</h1>
        </div>
        <NeonButton onClick={handlePublish} isLoading={isPublishing} variant="gold" className="px-7 py-3">
          <Send size={18} />
          Publish Now
        </NeonButton>
      </div>

      <div className="grid min-h-[calc(100vh-210px)] grid-cols-1 gap-6 lg:grid-cols-2">
        <GlassCard className="flex h-full flex-col overflow-hidden p-0">
          <div className="flex gap-2 border-b border-white/10 bg-black/30 p-4">
            <input
              type="text"
              placeholder="Post Title..."
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="flex-1 border-none bg-transparent text-xl font-black text-stone-50 outline-none placeholder:text-stone-700"
            />
          </div>
          <textarea
            className="hide-scrollbar flex-1 resize-none border-none bg-transparent p-6 font-mono text-sm leading-relaxed text-stone-300 outline-none placeholder:text-stone-700"
            value={content}
            onChange={(e) => setContent(e.target.value)}
            placeholder="Write your markdown here..."
          />
          <div className="flex items-center gap-4 border-t border-white/10 bg-black/30 p-3 text-stone-500">
            <input ref={fileInputRef} type="file" accept="image/*" className="hidden" onChange={(e) => handleImageUpload(e.target.files?.[0])} />
            <button title="Upload image" onClick={() => fileInputRef.current?.click()} className="transition-colors hover:text-gold-200"><ImageIcon size={18} /></button>
            <button title="Insert link" onClick={() => insertText('[Link title](https://example.com)')} className="transition-colors hover:text-gold-200"><LinkIcon size={18} /></button>
            <button title="Insert hashtags" onClick={() => insertText(hashtagSuggestions.slice(0, 3).join(' '))} className="transition-colors hover:text-gold-200"><Hash size={18} /></button>
            <span className="ml-auto text-xs font-bold uppercase tracking-[0.16em]">{content.length} characters</span>
          </div>
        </GlassCard>

        <div className="flex h-full flex-col gap-6">
          <GlassCard className="p-4">
            <div className="mb-3 flex items-center gap-2">
              <Sparkles className="text-gold-200" size={17} />
              <h3 className="text-sm font-black uppercase tracking-[0.2em] text-stone-400">Publish To</h3>
            </div>
            <div className="flex flex-wrap gap-3">
              {platformIds.map((p) => {
                const info = getPlatformInfo(p);
                const isSelected = selectedPlatforms.includes(p);
                const isConnected = connectedPlatforms.includes(p);
                return (
                  <button
                    key={p}
                    onClick={() => isConnected && togglePlatform(p)}
                    disabled={!isConnected}
                    className={cn(
                      'flex items-center gap-2 rounded-xl border px-4 py-2 text-sm font-bold transition-all duration-300',
                      !isConnected && 'cursor-not-allowed border-white/5 bg-white/[0.035] text-stone-700',
                      isConnected && !isSelected && 'border-white/10 bg-white/[0.055] text-stone-300 hover:border-agave-300/30 hover:bg-agave-300/10',
                      isConnected && isSelected && 'border-gold-300/50 bg-gold-300/15 text-gold-200 shadow-[0_0_16px_rgba(180,157,92,0.24)]'
                    )}
                  >
                    <span className="text-xs font-black">{info?.mark ?? p}</span>
                    {info?.name ?? p}
                  </button>
                );
              })}
            </div>
            <div className="mt-5 border-t border-white/10 pt-4">
              <h3 className="mb-3 text-sm font-black uppercase tracking-[0.2em] text-stone-400">Hashtag Suggestions</h3>
              <div className="flex flex-wrap gap-2">
                {hashtagSuggestions.map((tag) => (
                  <button key={tag} onClick={() => insertText(tag)} className="rounded-full border border-agave-300/25 bg-agave-300/10 px-3 py-1 text-sm font-bold text-agave-100 hover:border-gold-300/35 hover:text-gold-200">
                    {tag}
                  </button>
                ))}
              </div>
            </div>
          </GlassCard>

          <GlassCard className="prose prose-invert prose-stone hide-scrollbar max-w-none flex-1 overflow-y-auto">
            {title && <h1>{title}</h1>}
            <ReactMarkdown>{content}</ReactMarkdown>
          </GlassCard>
        </div>
      </div>
    </AnimatedLayout>
  );
}
