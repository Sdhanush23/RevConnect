package com.revconnect.service;

import com.revconnect.dao.BusinessLinkDAO;
import com.revconnect.model.BusinessLink;

import java.util.List;

public class BusinessLinkService {

    private BusinessLinkDAO linkDAO = new BusinessLinkDAO();

    public boolean addLink(BusinessLink link) {
        return linkDAO.addLink(link);
    }

    public List<BusinessLink> getLinksByBusiness(int businessId) {
        return linkDAO.getLinksByBusiness(businessId);
    }

    public boolean deleteLink(int linkId, int businessId) {
        return linkDAO.deleteLink(linkId, businessId);
    }
}
