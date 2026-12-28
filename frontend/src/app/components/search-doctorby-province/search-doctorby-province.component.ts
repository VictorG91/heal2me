import { Component, EventEmitter, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-search-doctorby-province',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './search-doctorby-province.component.html',
  styleUrl: './search-doctorby-province.component.css'
})
export class SearchDoctorbyProvinceComponent {

    searchForm: any;
    searchInput = "";
    @Output() dataSearched: EventEmitter<string> = new EventEmitter();

    getDataSearch(form: any){
        const search = form.value.input;
        this.dataSearched.emit(search);
    }

}
