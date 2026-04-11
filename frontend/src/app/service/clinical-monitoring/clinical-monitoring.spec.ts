import { TestBed } from '@angular/core/testing';

import { ClinicalMonitoring } from './clinical-monitoring';

describe('ClinicalMonitoring', () => {
  let service: ClinicalMonitoring;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ClinicalMonitoring);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
