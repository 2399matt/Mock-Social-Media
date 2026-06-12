import {Component} from '@angular/core';
import {ProfileResponse, ProfileService} from "../../services/profile.service";
import {ActivatedRoute} from "@angular/router";
import {AuthService} from "@auth0/auth0-angular";
import {map, switchMap, take, tap} from "rxjs";
import {FollowerComponent} from "../follower/follower.component";
import {FormControl, FormGroup, ReactiveFormsModule} from "@angular/forms";
import {PostComponent} from "../post/post.component";
import {FollowerService} from "../../services/follower.service";

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [
    FollowerComponent,
    ReactiveFormsModule,
    PostComponent
  ],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent {

  profileForm!: FormGroup;
  file: File | null = null;
  activeProfile!: ProfileResponse;
  isOwnProfile: boolean = false;
  isEditMode = false;
  currentUserFollowingIds: string[] = [];
  activeTab: 'user' | 'liked' = 'user';

  constructor(private followService: FollowerService, private profileService: ProfileService, private route: ActivatedRoute, private auth: AuthService) {

  }

  get username() {
    return this.profileForm.get('username');
  }

  get description() {
    return this.profileForm.get('description');
  }

  ngOnInit(): void {
    this.route.paramMap.pipe(
      switchMap(params => {
        const id = params.get('id');
        if (!id) throw new Error('No ID');
        this.fetchProfile(id);
        return this.auth.user$.pipe(
          take(1),
          map(user => user?.sub === id)
        );
      })
    ).subscribe({
      next: isOwn => {
        this.isOwnProfile = isOwn;
      },
      error: err => console.log(err)
    });
    this.followService.currUserFollows$.pipe(
      map(res => res.following.map(f => f.userId)),
      tap((ids) => this.currentUserFollowingIds = ids)
    ).subscribe();
  }

  fetchProfile(id: string): void {
    this.profileService.fetchCurrentUserProfile(id).subscribe({
      next: (res) => {
        this.activeProfile = res;
        //FOR DEV!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
        //this.activeProfile.avatarUrl = 'http://localhost:8080' + this.activeProfile.avatarUrl;
        this.profileForm = new FormGroup({
          username: new FormControl(this.activeProfile ? this.activeProfile.username : ''),
          description: new FormControl(this.activeProfile ? this.activeProfile.description : ''),
        });
      },
      error: err => console.log(err)
    });
  }

  onFileUpload(event: Event) {
    const inputFile = event.target as HTMLInputElement;
    if (inputFile.files && inputFile.files[0]) {
      this.file = inputFile.files[0];
    }
    this.changeAvatar();
  }

  changeAvatar(): void {
    if (!this.file) {
      return;
    }
    this.profileService.changeAvatar(this.file).subscribe({
      next: (res) => {
        console.log('file uploaded.');
        //this.activeProfile.avatarUrl = `http://localhost:8080${res.avatarUrl}`;
        this.activeProfile.avatarUrl = res.avatarUrl;
      },
      error: err => console.log(err)
    });
  }

  //TODO Have a usernameChanged flag that is returned from Spring, display error if not true. (username may be taken!!)
  onSubmit(): void {
    if (this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }
    const username = this.username?.value;
    const description = this.description?.value;
    this.profileService.updateProfile(username, description).subscribe({
      next: (res) => {
        this.profileForm.patchValue({
          username: res.username,
          description: res.description
        });
        this.activeProfile.username = res.username;
        this.activeProfile.description = res.description;
        this.isEditMode = false;
      },
      error: err => console.log(err)
    })
  }

  toggleEdit(): void {
    this.isEditMode = !this.isEditMode;
  }

  isFollowing(): boolean {
    if (this.isOwnProfile) {
      return true;
    }
    return this.currentUserFollowingIds.includes(this.activeProfile.userId);
  }

  sendFollowRequest(): void {
    this.followService.sendFollowerRequest(this.activeProfile.userId).subscribe({
      next: () => console.log('request sent'),
      error: err => console.log(err)
    });
  }

  unfollowUser(): void {
    this.followService.unfollowUser(this.activeProfile
      .userId).subscribe({
      next: () => console.log('unfollow request sent'),
      error: err => console.log(err)
    });
    this.currentUserFollowingIds = this.currentUserFollowingIds.filter(id => id !== this.activeProfile.userId);
  }

  setActiveTab(tab: 'user' | 'liked'): void {
    this.activeTab = tab;
  }
}
