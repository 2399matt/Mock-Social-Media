import {Component, Input, SimpleChanges} from '@angular/core';
import {Comment, CommentService} from "../../services/comment.service";
import {FormControl, ReactiveFormsModule, Validators} from "@angular/forms";

@Component({
  selector: 'app-comment',
  standalone: true,
  imports: [
    ReactiveFormsModule
  ],
  templateUrl: './comment.component.html',
  styleUrl: './comment.component.css'
})
export class CommentComponent {

  @Input() postId!: number;
  newComment: FormControl;
  comments: Comment[] = [];

  constructor(private commentService: CommentService) {
    this.newComment = new FormControl('', [Validators.required, Validators.minLength(1), Validators.maxLength(255)])
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['postId']) {
      this.fetchComments();
    }
  }

  fetchComments(): void {
    this.commentService.fetchComments(this.postId).subscribe({
      next: res => this.comments = res,
      error: err => console.log(err)
    });
  }

  //TODO Can we not just push the new comment client-side to avoid the re-fetch? (need the POST to return the comment DTO if we do tho)
  onSubmit(): void {
    if (this.newComment.invalid) {
      this.newComment.markAsTouched();
      return;
    }
    const body: string = this.newComment?.value;
    this.commentService.createComment(this.postId, body).subscribe({
      next: (comment) => {
        this.newComment.reset();
        // this.fetchComments();
        this.comments.push(comment);
      },
      error: err => console.log(err)
    });
  }

}
