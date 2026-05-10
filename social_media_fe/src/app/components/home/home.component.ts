import {Component} from '@angular/core';
import {ActivatedRoute} from "@angular/router";
import {PostComponent} from "../post/post.component";

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
    PostComponent
  ],
  templateUrl: './home.component.html',
  styleUrl: './home.component.css'
})
export class HomeComponent {

  //TODO Two modes: all, and feed. These will taken in as params and set for the post-component selector in the html.
  // Buttons are in the navbar, links already set.
  mode: 'feed' | 'all' = 'all';

  constructor(private route: ActivatedRoute) {

  }

  ngOnInit(): void {
    this.route.paramMap.subscribe({
      next: (params) => {
        const mode = params.get('mode');
        if (mode === 'feed' || mode === 'all') {
          console.log('Mode switched!', mode);
          this.mode = mode;
        }
      }
    });
  }
}
