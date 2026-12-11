import { RenderMode, ServerRoute } from '@angular/ssr';
import { SEO_PAGES } from './core/seo-pages';

const seoRoutes: ServerRoute[] = SEO_PAGES.map((pagina) => ({
  path: pagina.slug,
  renderMode: RenderMode.Prerender,
}));

export const serverRoutes: ServerRoute[] = [
  { path: '', renderMode: RenderMode.Prerender },
  ...seoRoutes,
  { path: 'pedido/:id', renderMode: RenderMode.Client },
  { path: '**', renderMode: RenderMode.Client },
];
