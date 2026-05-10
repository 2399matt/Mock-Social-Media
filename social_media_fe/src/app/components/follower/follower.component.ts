import {Component, EventEmitter, Input, Output, SimpleChanges} from '@angular/core';
import {FollowerListItem, FollowerService} from "../../services/follower.service";
import {RouterLink} from "@angular/router";
import {catchError, EMPTY, map, take, tap} from "rxjs";

@Component({
  selector: 'app-follower',
  standalone: true,
  imports: [
    RouterLink
  ],
  templateUrl: './follower.component.html',
  styleUrl: './follower.component.css'
})
export class FollowerComponent {

  followers: FollowerListItem[] = [];
  following: FollowerListItem[] = [];
  @Input() isOwnProfile!: boolean;
  @Input() userId!: string;

  constructor(private followerService: FollowerService) {

  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['userId']) {
      this.fetchFollows();
      // this.fetchFollowerList();
      // this.fetchFollowingList();
    }
  }

  fetchFollows(): void {
    if(this.isOwnProfile) {
      this.followerService.currUserFollows$.pipe(take(1)).subscribe({
        next: (res) => {
          this.followers = res.followers;
          this.following = res.following;
        },
        error: err => console.log(err)
      });
    } else {
      this.followerService.fetchUserFollows(this.userId).subscribe({
        next: (res) => {
          this.followers = res.followers;
          this.following = res.following;
        },
        error: err => console.log(err)
      });
    }
  }

  //TODO Possibly useless branch, could always fetch by id.
  fetchFollowerList(): void {
    // if (this.isOwnProfile) {
    //   this.followerService.fetchCurrentUserFollowers().subscribe({
    //     next: res => {
    //       this.followers = res;
    //     },
    //     error: err => console.log(err)
    //   });
    // } else {
    //   this.followerService.fetchUserFollowers(this.userId).subscribe({
    //     next: res => {
    //       this.followers = res;
    //     },
    //     error: err => console.log(err)
    //   });
    // }
  }

  fetchFollowingList(): void {
    // if (this.isOwnProfile) {
    //   this.followerService.fetchCurrentUserFollowing().subscribe({
    //     next: res => this.following = res,
    //     error: err => console.log(err)
    //   });
    // } else {
    //   this.followerService.fetchUserFollowing(this.userId).subscribe({
    //     next: res => this.following = res,
    //     error: err => console.log(err)
    //   });
    //   //TODO Could change this to a flag for the follow/unfollow on other user profiles, rather than load all id's.
    //   this.followerService.fetchCurrentUserFollowing().pipe(
    //     map(res => res.map(f => f.userId)),
    //     tap(ids => this.currUserFollowings.emit(ids)),
    //     catchError(err => {
    //       console.log(err)
    //       return EMPTY
    //     })).subscribe();
    // }
  }

}
