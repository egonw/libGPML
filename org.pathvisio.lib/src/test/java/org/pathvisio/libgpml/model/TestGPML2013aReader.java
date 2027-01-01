package org.pathvisio.libgpml.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.File;
import java.util.List;

import org.bridgedb.Xref;
import org.jdom2.Element;
import org.junit.jupiter.api.Test;
import org.pathvisio.libgpml.model.DataNode.State;
import org.pathvisio.libgpml.model.type.ShapeType;
import org.pathvisio.libgpml.util.XrefUtils;

/**
 * Tests for GPML2013aReader class.
 */
class TestGPML2013aReader {

	private Xref readXref(String database, String id) throws Exception {
		Element xref = new Element("Xref").setAttribute("Database", database).setAttribute("ID", id);
		return GPML2013aReader.GPML2013aREADER.readXref(new Element("DataNode").addContent(xref));
	}

	/**
	 * An Xref with only a data source or only an identifier is kept.
	 */
	@Test
	void readIncompleteXref() throws Exception {
		Xref noID = readXref("Ensembl", "");
		assertEquals("", noID.getId());
		assertEquals("Ensembl", noID.getDataSource().getFullName());

		Xref noDatabase = readXref("", "1");
		assertEquals("1", noDatabase.getId());
		assertNull(noDatabase.getDataSource());
	}

	/**
	 * Reads a valid GPML2013a file with incomplete Xrefs.
	 */
	@Test
	void readFileWithIncompleteXrefs() throws Exception {
		File file = new File(getClass().getResource("/incomplete-xrefs-v2013a.gpml").toURI());
		PathwayModel model = new PathwayModel();
		model.readFromXml(file, true);

		Xref noID = model.getDataNodes().get(0).getXref();
		assertEquals("", noID.getId());
		assertEquals("Ensembl", noID.getDataSource().getFullName());

		Xref noDatabase = model.getInteractions().get(0).getXref();
		assertEquals("1", noDatabase.getId());
		assertNull(noDatabase.getDataSource());
	}

	/**
	 * The sitegrpid from the comment of a state is kept as Xref if the Xref element is empty,
	 * but an Xref element with content has priority.
	 */
	@Test
	void readStateXrefs() throws Exception {
		File file = new File(getClass().getResource("/state-xrefs-v2013a.gpml").toURI());
		PathwayModel model = new PathwayModel();
		model.readFromXml(file, true);
		List<State> states = model.getDataNodes().get(0).getStates();

		Xref fromComment = states.get(0).getXref();
		assertNotNull(fromComment);
		assertEquals("447748", fromComment.getId());
		assertEquals(GPML2013aFormatAbstract.SITEGRPID_DB,
				XrefUtils.getXrefDataSourceStr(fromComment.getDataSource()));

		Xref fromElement = states.get(1).getXref();
		assertEquals("ENSG00000132155", fromElement.getId());
		assertEquals("Ensembl", fromElement.getDataSource().getFullName());
	}

	/**
	 * A cellular component only replaces the shape type if that is the usual one.
	 */
	@Test
	void readCellularComponentShapes() throws Exception {
		File file = new File(getClass().getResource("/cellular-component-shapes-v2013a.gpml").toURI());
		PathwayModel model = new PathwayModel();
		model.readFromXml(file, true);

		Shape oval = model.getShapes().get(0);
		assertEquals(ShapeType.OVAL, oval.getShapeType());
		assertEquals("Cell", oval.getDynamicProperty(GPML2013aFormatAbstract.CELL_CMPNT_KEY));

		Shape roundedRectangle = model.getShapes().get(1);
		assertEquals(ShapeType.CELL, roundedRectangle.getShapeType());
		assertNull(roundedRectangle.getDynamicProperty(GPML2013aFormatAbstract.CELL_CMPNT_KEY));
	}

}
