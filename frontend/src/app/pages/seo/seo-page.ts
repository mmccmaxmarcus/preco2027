import { DOCUMENT } from '@angular/common';
import { Component, inject } from '@angular/core';
import { Meta, Title } from '@angular/platform-browser';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Calculadora } from '../../calculadora/calculadora';
import { SEO_PAGES, SITE_URL, SeoPage } from '../../core/seo-pages';

@Component({
  selector: 'app-seo-page',
  imports: [RouterLink, Calculadora],
  templateUrl: './seo-page.html',
})
export class SeoPageComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly titulo = inject(Title);
  private readonly meta = inject(Meta);
  private readonly doc = inject(DOCUMENT);

  readonly pagina: SeoPage;
  readonly outras: SeoPage[];

  constructor() {
    const slug = this.route.snapshot.data['slug'] as string | undefined;
    this.pagina = SEO_PAGES.find((p) => p.slug === slug) ?? SEO_PAGES[0];
    this.outras = SEO_PAGES.filter((p) => p.slug !== this.pagina.slug);
    this.aplicarSeo();
  }

  private aplicarSeo(): void {
    const url = `${SITE_URL}/${this.pagina.slug}`;

    this.titulo.setTitle(this.pagina.titulo);
    this.meta.updateTag({ name: 'description', content: this.pagina.descricao });
    this.meta.updateTag({ property: 'og:title', content: this.pagina.titulo });
    this.meta.updateTag({ property: 'og:description', content: this.pagina.descricao });
    this.meta.updateTag({ property: 'og:type', content: 'article' });
    this.meta.updateTag({ property: 'og:url', content: url });

    let canonical = this.doc.querySelector<HTMLLinkElement>('link[rel="canonical"]');
    if (!canonical) {
      canonical = this.doc.createElement('link');
      canonical.rel = 'canonical';
      this.doc.head.appendChild(canonical);
    }
    canonical.href = url;

    this.doc.querySelectorAll('script[data-seo-jsonld]').forEach((node) => node.remove());
    const script = this.doc.createElement('script');
    script.type = 'application/ld+json';
    script.setAttribute('data-seo-jsonld', 'true');
    script.text = JSON.stringify({
      '@context': 'https://schema.org',
      '@type': 'FAQPage',
      mainEntity: this.pagina.faq.map((item) => ({
        '@type': 'Question',
        name: item.pergunta,
        acceptedAnswer: { '@type': 'Answer', text: item.resposta },
      })),
    });
    this.doc.head.appendChild(script);
  }
}
