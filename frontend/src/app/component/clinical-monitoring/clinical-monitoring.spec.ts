import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ClinicalMonitoring } from './clinical-monitoring';

describe('ClinicalMonitoring', () => {
  let component: ClinicalMonitoring;
  let fixture: ComponentFixture<ClinicalMonitoring>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ClinicalMonitoring]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ClinicalMonitoring);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
