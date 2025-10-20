package com.example.eventtracker.facade;

import com.example.eventtracker.dto.EventStatusRequestDto;
import com.example.eventtracker.facade.impl.EventTrackerFacadeImpl;
import com.example.eventtracker.facade.mapper.EventMapper;
import com.example.eventtracker.repository.model.LiveEvent;
import com.example.eventtracker.service.EventTrackerService;
import com.example.eventtracker.util.Status;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventTrackerFacadeImplTest {

    @Mock
    EventTrackerService service;

    @Mock
    EventMapper mapper;

    @InjectMocks
    EventTrackerFacadeImpl facade;

    @Test
    void save_mapsDtoToModel_callsService_and_returnsMappedDto() {
        var dtoIn  = new EventStatusRequestDto("E1", Status.LIVE);
        var model  = new LiveEvent("E1", Status.LIVE);
        var saved  = new LiveEvent("E1", Status.LIVE);
        var dtoOut = new EventStatusRequestDto("E1", Status.LIVE);

        when(mapper.toModel(dtoIn)).thenReturn(model);
        when(service.save(model)).thenReturn(saved);
        when(mapper.toDto(saved)).thenReturn(dtoOut);

        var result = facade.save(dtoIn);

        assertThat(result).isEqualTo(dtoOut);
        InOrder inOrder = inOrder(mapper, service);
        inOrder.verify(mapper).toModel(dtoIn);
        inOrder.verify(service).save(model);
        inOrder.verify(mapper).toDto(saved);
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    void getAllLiveEvents_returnsMappedCollection() {
        var m1 = new LiveEvent("A", Status.LIVE);
        var m2 = new LiveEvent("B", Status.LIVE);

        when(service.getAllLiveEvents()).thenReturn(List.of(m1, m2));
        when(mapper.toDto(m1)).thenReturn(new EventStatusRequestDto("A", Status.LIVE));
        when(mapper.toDto(m2)).thenReturn(new EventStatusRequestDto("B", Status.LIVE));

        var result = facade.getAllLiveEvents();

        assertThat(result)
                .extracting(EventStatusRequestDto::eventId)
                .containsExactly("A", "B");

        verify(service).getAllLiveEvents();
        verify(mapper).toDto(m1);
        verify(mapper).toDto(m2);
        verifyNoMoreInteractions(service, mapper);
    }

    @Test
    void getAllLiveEvents_emptyList_isHandled() {
        when(service.getAllLiveEvents()).thenReturn(List.of());

        var result = facade.getAllLiveEvents();

        assertThat(result).isEmpty();
        verify(service).getAllLiveEvents();
        verifyNoInteractions(mapper);
    }
}