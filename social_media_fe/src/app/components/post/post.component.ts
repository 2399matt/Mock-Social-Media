import {Component, Input, SimpleChanges} from '@angular/core';
import {PostResponse, PostService} from "../../services/post.service";
import {DatePipe} from "@angular/common";
import {RouterLink} from "@angular/router";
import {FormControl, ReactiveFormsModule} from "@angular/forms";
import {debounceTime, distinctUntilChanged} from "rxjs";
import {CommentComponent} from "../comment/comment.component";

@Component({
  selector: 'app-post',
  standalone: true,
  imports: [
    DatePipe,
    RouterLink,
    ReactiveFormsModule,
    CommentComponent
  ],
  templateUrl: './post.component.html',
  styleUrl: './post.component.css'
})
export class PostComponent {

  //TODO 'liked' will be passed from profile only.
  @Input() mode: 'user' | 'all' | 'feed' | 'liked' = 'feed';
  @Input() userId: string | null = null;
  searchTerm: FormControl = new FormControl();
  posts: PostResponse[] = [];
  currentPage: number = 1;
  totalPages: number = 1;
  expandedPostId: number | null = null;
  usersLikedPosts: number[] = [];

  constructor(private postService: PostService) {

  }

  ngOnInit(): void {
    this.searchTerm.valueChanges.pipe(
      debounceTime(500),
      distinctUntilChanged()
    ).subscribe(term => {
      this.fetchPosts();
    });
    this.postService.fetchCurrentUserLikedPosts().subscribe({
      next: posts => this.usersLikedPosts = posts,
      error: error => console.log(error)
    });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['mode'] || changes['userId']) {
      console.log('!!!!!!!!!!!!!!!!!! currentPage reset to 1 in ngOnChanges');
      this.currentPage = 1;
      this.fetchPosts();
    }
  }

  fetchPosts(): void {
    switch (this.mode) {
      case 'user':
        if (!this.userId) throw Error('User ID is required for posts.');
        this.postService.fetchUsersPosts(this.userId, this.currentPage).subscribe({
          next: posts => {
            this.posts = posts.content;
            this.totalPages = posts.page.totalPages;
            console.log('totalPages set to: ', this.totalPages);
          },
          error: err => console.log(err)
        });
        break;
      case 'feed':
        this.postService.fetchUsersFeed(this.currentPage, this.searchTerm?.value).subscribe({
          next: posts => {
            this.posts = posts.content;
            this.totalPages = posts.page.totalPages;
            console.log('totalPages set to: ', this.totalPages);
          },
          error: err => console.log(err)
        });
        break;
      case 'liked':
        if (!this.userId) return;
        //TODO no page # passed?
        this.postService.fetchUserLikedPosts(this.userId).subscribe({
          next: posts => {
            this.posts = posts.content;
            this.totalPages = posts.page.totalPages;
          },
          error: err => console.log(err)
        });
        break;
      case 'all':
        this.postService.fetchAllPosts(this.currentPage, this.searchTerm?.value).subscribe({
          next: (posts) => {
            this.posts = posts.content;
            this.totalPages = posts.page.totalPages;
            console.log('totalPages set to: ', this.totalPages);
          },
          error: err => console.log(err)
        });
        break;
    }
  }

  toggleComments(postId: number): void {
    this.expandedPostId = (postId == this.expandedPostId) ? null : postId;
  }

  //TODO fix.
  likePost(postId: number): void {
    this.postService.likePost(postId).subscribe({
      next: () => {
        const post = this.posts.find(post => post.id === postId);
        if (post) {
          // inc client-side instead of re-fetching.
          post.likes++;
        }
      },
      error: err => console.log(err)
    });
  }


  goToPage(page: number): void {
    console.log('goToPage called with page #:', page);
    if (page > 0 && page <= this.totalPages) {
      this.currentPage = page;
      this.fetchPosts();
    }
  }

}
