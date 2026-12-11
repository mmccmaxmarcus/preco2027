import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Calculadora } from '../../calculadora/calculadora';
import { SEO_PAGES } from '../../core/seo-pages';

@Component({
  selector: 'app-home',
  imports: [RouterLink, Calculadora],
  templateUrl: './home.html',
})
export class Home {
  readonly paginas = SEO_PAGES;
}
