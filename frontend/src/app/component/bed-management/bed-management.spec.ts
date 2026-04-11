import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BedManagement } from './bed-management';

describe('BedManagement', () => {
  let component: BedManagement;
  let fixture: ComponentFixture<BedManagement>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BedManagement]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BedManagement);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
