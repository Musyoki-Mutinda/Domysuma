import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { BlogService } from '../../../core/services/blog.service';

@Component({
  selector: 'app-blog-list',
  templateUrl: './blog-list.component.html',
  styleUrls: ['./blog-list.component.scss']
})
export class BlogListComponent implements OnInit {

  adminPosts: any[] = [];
  archDailyPosts: any[] = [];
  filteredAdminPosts: any[] = [];
  filteredArchDailyPosts: any[] = [];

  loading = true;
  error = false;

  categories = ['All', 'Residential', 'Commercial', 'Interior', 'Urban', 'Sustainability'];
  selectedCategory = 'All';

  // ── Fallback if admin API is empty ──
  localPosts = [
    {
      title: 'Modern House Design in Nairobi',
      author: 'Leone Mutinda',
      date: new Date('2025-09-01'),
      image: '/assets/images/AboutUs_Placeholder.jpg',
      excerpt: 'A look into modern residential architecture inspired by minimalism.',
      category: 'Residential',
      slug: 'modern-house-nairobi',
      link: null
    },
    {
      title: 'Sustainable Building Practices in Kenya',
      author: 'Domysuma Team',
      date: new Date('2025-08-20'),
      image: '/assets/images/AboutUs_Placeholder.jpg',
      excerpt: 'Exploring eco-friendly materials shaping construction in East Africa.',
      category: 'Sustainability',
      slug: 'sustainable-building-kenya',
      link: null
    },
    {
      title: 'The Future of Urban Planning in Africa',
      author: 'Domysuma Insights',
      date: new Date('2025-07-15'),
      image: '/assets/images/AboutUs_Placeholder.jpg',
      excerpt: 'A vision for more sustainable, people-centered African cities.',
      category: 'Urban',
      slug: 'urban-planning-africa',
      link: null
    }
  ];

  // ── Press & News mentions (external articles featuring Domysuma) ──
  pressPosts: any[] = [
    {
      title: 'UNHCR Charity Golf Tournament Returns – Domysuma Architects Named Title Sponsor',
      author: 'Citizen Reporter',
      date: new Date('2026-06-17'),
      image: 'https://assets.citizen.digital/170456/conversions/a1baa330-002f-4e44-a74c-48716abfa5f7_2-og_image.webp',
      excerpt: 'Domysuma Architects has been unveiled as the title sponsor of the fifth edition of the UNHCR Charity Golf Tournament, set for June 19, 2026, at Muthaiga Country Club in Nairobi. The tournament raises funds for education programmes benefiting refugee and host community youth across Kenya.',
      link: 'https://citizen.digital/article/unhcr-charity-golf-tournament-returns-to-raise-funds-for-education-names-title-sponsor-n384801',
      slug: null,
      category: 'All',
      source: 'Citizen Digital'
    }
    // To add more press mentions in future, insert additional objects here following the same structure above
  ];

  filteredPressPosts: any[] = [];

  constructor(private http: HttpClient, private blogService: BlogService) {}

  ngOnInit(): void {
    this.loadBothSections();
  }

  loadBothSections(): void {
    const adminFetch$ = this.blogService.getBlogs().pipe(
      catchError(err => {
        console.error('❌ Admin blogs fetch failed:', err);
        return of([]);
      })
    );

    const archDailyFetch$ = this.http.get<any>(
      'https://api.rss2json.com/v1/api.json?rss_url=https://www.archdaily.com/feed.xml'
    ).pipe(
      catchError(err => {
        console.error('❌ ArchDaily feed fetch failed:', err);
        return of(null);
      })
    );

    forkJoin([adminFetch$, archDailyFetch$]).subscribe({
      next: ([adminData, archDailyData]) => {

        // ── Admin posts ──
        if (adminData && adminData.length > 0) {
          this.adminPosts = adminData.map(blog => ({
            ...blog,
            date: new Date(blog.date),
            image: blog.image || '/assets/images/AboutUs_Placeholder.jpg',
            link: null,
            slug: blog.slug
          })).sort((a, b) => {
            if (a.featured && !b.featured) return -1;
            if (!a.featured && b.featured) return 1;
            return new Date(b.date).getTime() - new Date(a.date).getTime();
          });
        } else {
          this.adminPosts = this.localPosts;
        }

        // ── ArchDaily posts ──
        if (archDailyData?.status === 'ok' && archDailyData.items?.length) {
          this.archDailyPosts = archDailyData.items.map((item: any) => ({
            title: item.title,
            author: item.author || 'ArchDaily',
            date: new Date(item.pubDate),
            image: item.enclosure?.link || '/assets/images/AboutUs_Placeholder.jpg',
            excerpt: item.contentSnippet || '',
            link: item.link,
            slug: null,
            category: this.detectCategory(item.title)
          }));
        } else {
          console.warn('⚠️ ArchDaily returned no data.');
          this.archDailyPosts = [];
        }

        this.applyFilter();
        this.loading = false;
      },
      error: (err) => {
        console.error('❌ Unexpected error:', err);
        this.error = true;
        this.adminPosts = this.localPosts;
        this.archDailyPosts = [];
        this.applyFilter();
        this.loading = false;
      }
    });
  }

  filterByCategory(category: string): void {
    this.selectedCategory = category;
    this.applyFilter();
  }

  private applyFilter(): void {
    if (this.selectedCategory === 'All') {
      this.filteredAdminPosts = this.adminPosts;
      this.filteredArchDailyPosts = this.archDailyPosts;
      this.filteredPressPosts = this.pressPosts;
    } else {
      this.filteredAdminPosts = this.adminPosts.filter(p => p.category === this.selectedCategory);
      this.filteredArchDailyPosts = this.archDailyPosts.filter(p => p.category === this.selectedCategory);
      this.filteredPressPosts = this.pressPosts.filter(p => p.category === this.selectedCategory);
    }
  }

  private detectCategory(title: string): string {
    const lower = title.toLowerCase();
    if (lower.includes('residential') || lower.includes('house')) return 'Residential';
    if (lower.includes('office') || lower.includes('commercial')) return 'Commercial';
    if (lower.includes('interior')) return 'Interior';
    if (lower.includes('urban')) return 'Urban';
    if (lower.includes('sustain') || lower.includes('green')) return 'Sustainability';
    return 'All';
  }

  onImageError(event: any): void {
    event.target.src = '/assets/images/AboutUs_Placeholder.jpg';
  }
}