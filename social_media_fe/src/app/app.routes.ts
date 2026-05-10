import {Routes} from '@angular/router';
import {ProfileComponent} from "./components/profile/profile.component";
import {AuthGuard} from "@auth0/auth0-angular";
import {HomeComponent} from "./components/home/home.component";
import {PostCreatorComponent} from "./components/post-creator/post-creator.component";

export const routes: Routes = [
  {path: 'profile/:id', component: ProfileComponent, canActivate: [AuthGuard]},
  {path: 'home/:mode', component: HomeComponent, canActivate: [AuthGuard]},
  {path: 'create-post', component: PostCreatorComponent, canActivate: [AuthGuard]}
];
