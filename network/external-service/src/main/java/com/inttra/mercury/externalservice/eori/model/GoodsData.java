
package com.inttra.mercury.externalservice.eori.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Java class for GoodsData complex type</p>.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.</p>
 * 
 * <pre>{@code
 * <complexType name="GoodsData">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="taric.code" type="{http://eori.ws.eos.dds.s/}NotificationTARICCodeContentType"/>
 *         <element name="description" type="{http://eori.ws.eos.dds.s/}LongTextContentType"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GoodsData", propOrder = {
    "taricCode",
    "description"
})
public class GoodsData {

    @XmlElement(name = "taric.code", required = true)
    protected String taricCode;
    @XmlElement(required = true)
    protected String description;

    /**
     * Gets the value of the taricCode property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getTaricCode() {
        return taricCode;
    }

    /**
     * Sets the value of the taricCode property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setTaricCode(String value) {
        this.taricCode = value;
    }

    /**
     * Gets the value of the description property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the value of the description property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDescription(String value) {
        this.description = value;
    }

}
