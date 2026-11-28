import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { BlogService } from '../../../core/services/blog.service';

@Component({
  selector: 'app-blog-detail',
  templateUrl: './blog-detail.component.html',
  styleUrls: ['./blog-detail.component.scss']
})
export class BlogDetailComponent implements OnInit {

  post: any = null;
  loading = true;
  error = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private blogService: BlogService
  ) {}

  ngOnInit(): void {
    const slug = this.route.snapshot.paramMap.get('slug');
    if (slug) {
      this.blogService.getBlogBySlug(slug).subscribe({
        next: (blog: any) => {
          this.post = blog;
          this.loading = false;
        },
        error: (err: any) => {
          console.error('❌ Error loading blog post:', err);
          this.error = true;
          this.loading = false;
        }
      });
    }
  }

  goBack(): void {
    this.router.navigate(['/blog']);
  }

  onImageError(event: any): void {
    event.target.src = '/assets/images/AboutUs_Placeholder.jpg';
  }
}