import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HospitalizationList } from './list-hospitalization';

describe('ListHospitalization', () => {
  let component: HospitalizationList;
  let fixture: ComponentFixture<HospitalizationList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HospitalizationList]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HospitalizationList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
