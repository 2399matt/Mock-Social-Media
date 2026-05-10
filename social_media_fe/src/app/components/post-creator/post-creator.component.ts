import {Component} from '@angular/core';
import {FormControl, ReactiveFormsModule, Validators} from "@angular/forms";
import {PostService} from "../../services/post.service";
import {Router} from "@angular/router";

@Component({
  selector: 'app-post-creator',
  standalone: true,
  imports: [
    ReactiveFormsModule
  ],
  templateUrl: './post-creator.component.html',
  styleUrl: './post-creator.component.css'
})
export class PostCreatorComponent {

  postContent: FormControl;

  constructor(private postService: PostService, private router: Router) {
    this.postContent = new FormControl<string>('', [Validators.required, Validators.minLength(1), Validators.maxLength(255)]);
  }

  onSubmit(): void {
    if (this.postContent.invalid) {
      this.postContent.markAsTouched();
      return;
    }
    const content = this.postContent.value;
    this.postService.createPost(content).subscribe({
      next: () => {
        this.postContent.reset();
        this.router.navigate(['/home/all']);
      },
      error: err => console.log(err)
    });
  }
}
