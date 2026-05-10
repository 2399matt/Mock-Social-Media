import {Component} from '@angular/core';
import {RouterOutlet} from '@angular/router';
import {LoginStatusComponent} from "./components/login-status/login-status.component";

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, LoginStatusComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  title = 'social_media_fe';
}
