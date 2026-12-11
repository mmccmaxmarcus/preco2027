import { Routes } from '@angular/router';
import { SEO_PAGES } from './core/seo-pages';
import { Home } from './pages/home/home';
import { PedidoPage } from './pages/pedido/pedido';
import { SeoPageComponent } from './pages/seo/seo-page';

export const routes: Routes = [
  { path: '', component: Home },
  ...SEO_PAGES.map((pagina) => ({
    path: pagina.slug,
    component: SeoPageComponent,
    data: { slug: pagina.slug },
  })),
  { path: 'pedido/:id', component: PedidoPage },
  { path: '**', redirectTo: '' },
];
