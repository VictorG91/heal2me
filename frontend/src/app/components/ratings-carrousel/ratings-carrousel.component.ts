import { Component, inject } from '@angular/core';
import { RatingService } from '../../services/rating.service';
import { IRating } from '../../interfaces/irating';
import { NgxStarsModule } from 'ngx-stars';

@Component({
  selector: 'app-ratings-carrousel',
  standalone: true,
  imports: [NgxStarsModule],
  templateUrl: './ratings-carrousel.component.html',
  styleUrl: './ratings-carrousel.component.css'
})
export class RatingsCarrouselComponent {

    ratingsService = inject(RatingService);

    isFinished = false;
    arrRatings: IRating[] = [];

    currentIndex = 0;
    autoSlideInterval: any;



    async ngOnInit(){
        try {
            this.arrRatings = await this.ratingsService.getAllRatings();
        } catch (error) {
            console.error('Error al cargar las reseñas:', error);
        } finally {
            this.isFinished = true;
            this.startAutoSlide();
        }
    }

    ngOnDestroy() {
        clearInterval(this.autoSlideInterval);
    }

    getVisibleRatings() {
      return this.arrRatings.slice(this.currentIndex, this.currentIndex + 3);
    }
  
    next() {
      if (this.currentIndex + 3 < this.arrRatings.length) {
        this.currentIndex++;
      } else {
        this.currentIndex = 0;
      }
    }
  
    prev() {
      if (this.currentIndex > 0) {
        this.currentIndex--;
      } else {
        this.currentIndex = Math.max(0, this.arrRatings.length - 3);
      }
    }

    startAutoSlide() {
        this.autoSlideInterval = setInterval(() => {
          this.next();
        }, 3000);
    }

}
