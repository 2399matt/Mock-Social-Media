import {Component} from '@angular/core';
import {AuthService} from "@auth0/auth0-angular";
import {ProfileService} from "../../services/profile.service";
import {RouterLink} from "@angular/router";
import {FollowerListItem, FollowerService} from "../../services/follower.service";

@Component({
  selector: 'app-login-status',
  standalone: true,
  imports: [
    RouterLink
  ],
  templateUrl: './login-status.component.html',
  styleUrl: './login-status.component.css'
})
export class LoginStatusComponent {

  pendingRequests: FollowerListItem[] = [];
  showPendingDropdown: boolean = false;
  currUserId: string | null = null;
  isAuthenticated: boolean = false;
  avatarUrl: string = 'http://localhost:8080/avatars/default.png';

  //avatarUrl: string = '/avatars/default.png';

  constructor(private auth: AuthService, private profileService: ProfileService, private followerService: FollowerService) {

  }

  ngOnInit(): void {
    this.auth.isAuthenticated$.subscribe(auth => {
      this.isAuthenticated = auth;
      if (this.isAuthenticated) {
        this.fetchUserAvatar();
        this.followerService.fetchPendingFollowerList().subscribe();
        this.followerService.loadCurrUserFollowings().subscribe();
      }
    });
    this.followerService.pendingFollowers$.subscribe({
      next: (res) => this.pendingRequests = res,
      error: err => console.log(err)
    });
  }

  login(): void {
    this.auth.loginWithRedirect();
  }

  logout(): void {
    this.auth.logout();
  }

  fetchUserAvatar(): void {
    if (this.isAuthenticated) {
      this.auth.user$.subscribe(user => {
        if (user && user.sub) {
          this.currUserId = user.sub;
          // backend will fetch id from access token.
          this.profileService.fetchUserAvatar().subscribe({
            next: (res) => this.avatarUrl = 'http://localhost:8080' + res,
            //next: (res) => this.avatarUrl = res,
            error: (err) => console.log(err)
          });
        }
      });
    }
  }

  acceptRequest(senderId: string): void {
    this.followerService.acceptFollowerRequest(senderId).subscribe({
      next: () => console.log('request sent'),
      error: err => console.log(err)
    });
  }

  rejectRequest(senderId: string): void {
    this.followerService.rejectFollowerRequest(senderId).subscribe({
      next: () => console.log('request rejected'),
      error: err => console.log(err)
    });
  }

  togglePendingDropdown(): void {
    this.showPendingDropdown = !this.showPendingDropdown;
  }
}
